package com.auraisland.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.Region
import android.os.Build
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.auraisland.core.cache.BitmapLruCache
import com.auraisland.core.layout.IslandLayoutMath
import com.auraisland.core.model.AnchorMode
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.CutoutPlacementMode
import com.auraisland.core.model.ExpandedCardWidthPreset
import com.auraisland.core.model.ExpansionLayoutStyle
import com.auraisland.core.model.IdleDisplayMode
import com.auraisland.core.model.IslandMode
import com.auraisland.core.model.UiScaleOption
import com.auraisland.core.state.IslandStateEngine
import com.auraisland.core.timer.StopwatchTimerController
import com.auraisland.media.MediaSessionMonitor
import com.auraisland.notifications.NotificationActionRegistry
import com.auraisland.overlay.ui.IslandOverlayRoot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Dual-layer zero-jitter 120Hz Dynamic Island window host:
 * 1. Fixed `MATCH_PARENT` × `440.dp` transparent `renderView` (`FLAG_NOT_TOUCHABLE`,
 *    `SOFT_INPUT_ADJUST_NOTHING`, `fitInsetsTypes = 0`). NEVER resized and NEVER calls
 *    `updateViewLayout()` during animations, drops, or per-second timer updates.
 * 2. Invisible `Region`-bounded `touchProxyView` positioned strictly over the active pill /
 *    expanded card rect, forwarding valid touches into `renderView` while passing all outside
 *    screen touches straight through to underlying apps.
 * 3. True 0 FPS lifecycle pause: calls `lifecycleOwner.onPause()` whenever idle-off, suppressed,
 *    or screen is off so Compose stops scheduling Choreographer frames completely.
 */
class IslandWindowManager(
    private val context: Context,
    private val useAccessibilityOverlay: Boolean,
    private val stateEngine: IslandStateEngine,
    private val settingsFlow: StateFlow<AuraSettings>,
    private val bitmapCache: BitmapLruCache,
    private val mediaMonitor: MediaSessionMonitor,
    private val notificationActions: NotificationActionRegistry,
    private val gestureExecutor: GestureActionExecutor,
    private val stopwatchController: StopwatchTimerController
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var lifecycleOwner: OverlayLifecycleOwner? = null
    private var uiScope: CoroutineScope? = null

    private var renderView: ComposeView? = null
    private var renderParams: WindowManager.LayoutParams? = null
    private var touchProxyView: View? = null
    private var touchParams: WindowManager.LayoutParams? = null

    private val measuredExpandedHeightFlow = MutableStateFlow<Float?>(null)
    private val touchableRegion = Region()
    private val lastTouchRect = Rect()
    private var lastRenderInlineFocused = false
    private var isLifecycleResumed = false
    private var isAttached = false

    private data class WindowLayoutKey(
        val mode: IslandMode,
        val primaryId: String?,
        val primaryClass: String?,
        val isScreenOn: Boolean,
        val isSuppressed: Boolean,
        val isInlineReplyFocused: Boolean,
        val enabled: Boolean,
        val idleDisplayMode: IdleDisplayMode,
        val showAlignmentGuide: Boolean,
        val anchorMode: AnchorMode,
        val detectedAnchor: AnchorMode,
        val cutoutPlacementMode: CutoutPlacementMode,
        val cutoutBottomDp: Float,
        val cutoutTopDp: Float,
        val cutoutEdgeMarginDp: Float,
        val cutoutWidthDp: Float,
        val offsetXDp: Float,
        val offsetYDp: Float,
        val compactWidthDp: Float,
        val maxCompactWidthDp: Float,
        val compactHeightDp: Float,
        val wideExpandedCard: Boolean,
        val expandedCardWidthPreset: ExpandedCardWidthPreset,
        val expandedCardWidthDp: Float,
        val expandedCardScale: UiScaleOption,
        val expansionLayoutStyle: ExpansionLayoutStyle,
        val hasMultiActivities: Boolean,
        val measuredExpandedHeightDp: Int?
    )

    @SuppressLint("ClickableViewAccessibility")
    fun attach() {
        if (isAttached) return
        val owner = OverlayLifecycleOwner().also { it.onCreate() }
        lifecycleOwner = owner
        uiScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

        val windowType = if (useAccessibilityOverlay) {
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        }

        val dm = context.resources.displayMetrics
        val density = dm.density
        val fixedHeightPx = (440f * density).roundToInt().coerceAtMost(dm.heightPixels)

        val rParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            fixedHeightPx,
            windowType,
            baseRenderFlags(focusable = false),
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 0
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING
            dimAmount = 0f
            flags = flags and WindowManager.LayoutParams.FLAG_DIM_BEHIND.inv()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                fitInsetsTypes = 0
                isFitInsetsIgnoringVisibility = true
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            } else {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                blurBehindRadius = 0
                flags = flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND.inv()
            }
        }
        renderParams = rParams

        val composeHost = ComposeView(context).apply {
            setBackgroundColor(Color.TRANSPARENT)
            elevation = 0f
            outlineProvider = null
            clipToOutline = false
            clipChildren = false
            clipToPadding = false
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setViewTreeLifecycleOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setOnTouchListener { v, event ->
                if (event.action == MotionEvent.ACTION_OUTSIDE &&
                    stateEngine.uiState.value.mode == IslandMode.EXPANDED
                ) {
                    stateEngine.collapse()
                    v.performClick()
                }
                false
            }
            setContent {
                IslandOverlayRoot(
                    stateEngine = stateEngine,
                    settingsFlow = settingsFlow,
                    bitmapCache = bitmapCache,
                    mediaMonitor = mediaMonitor,
                    notificationActions = notificationActions,
                    gestureExecutor = gestureExecutor,
                    stopwatchController = stopwatchController,
                    onExpandedHeightMeasuredDp = { measuredDp ->
                        measuredExpandedHeightFlow.value = measuredDp
                    }
                )
            }
        }

        val tParams = WindowManager.LayoutParams(
            1,
            1,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 0
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING
            dimAmount = 0f
            flags = flags and WindowManager.LayoutParams.FLAG_DIM_BEHIND.inv()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                fitInsetsTypes = 0
                isFitInsetsIgnoringVisibility = true
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            } else {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                blurBehindRadius = 0
                flags = flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND.inv()
            }
        }
        touchParams = tParams

        val proxy = View(context).apply {
            setWillNotDraw(true)
            setBackgroundColor(Color.TRANSPARENT)
            setOnTouchListener { v, event ->
                val targetRender = renderView ?: return@setOnTouchListener false
                when (event.actionMasked) {
                    MotionEvent.ACTION_OUTSIDE -> {
                        if (stateEngine.uiState.value.mode == IslandMode.EXPANDED) {
                            stateEngine.collapse()
                            v.performClick()
                        }
                        false
                    }
                    MotionEvent.ACTION_DOWN -> {
                        val rx = event.rawX.toInt()
                        val ry = event.rawY.toInt()
                        if (!touchableRegion.contains(rx, ry)) {
                            if (stateEngine.uiState.value.mode == IslandMode.EXPANDED) {
                                stateEngine.collapse()
                            }
                            return@setOnTouchListener false
                        }
                        val forwarded = MotionEvent.obtain(event)
                        try {
                            forwarded.offsetLocation(event.rawX - event.x, event.rawY - event.y)
                            targetRender.dispatchTouchEvent(forwarded)
                        } finally {
                            forwarded.recycle()
                        }
                        true
                    }
                    else -> {
                        val forwarded = MotionEvent.obtain(event)
                        try {
                            forwarded.offsetLocation(event.rawX - event.x, event.rawY - event.y)
                            targetRender.dispatchTouchEvent(forwarded)
                        } finally {
                            forwarded.recycle()
                        }
                        true
                    }
                }
            }
        }

        try {
            windowManager.addView(composeHost, rParams)
            windowManager.addView(proxy, tParams)
            renderView = composeHost
            touchProxyView = proxy
            isAttached = true
            lastRenderInlineFocused = false
            owner.onResume()
            isLifecycleResumed = true
            observeWindowUpdates()
        } catch (_: Throwable) {
            safeRemoveView(proxy)
            safeRemoveView(composeHost)
            uiScope?.cancel()
            uiScope = null
            owner.onDestroy()
            lifecycleOwner = null
            renderView = null
            touchProxyView = null
        }
    }

    fun detach() {
        if (!isAttached) return
        uiScope?.cancel()
        uiScope = null
        if (isLifecycleResumed) {
            lifecycleOwner?.onPause()
            isLifecycleResumed = false
        }
        touchProxyView?.let { proxy ->
            proxy.setOnTouchListener(null)
            safeRemoveView(proxy)
        }
        renderView?.let { view ->
            view.setOnTouchListener(null)
            safeRemoveView(view)
        }
        touchProxyView = null
        touchParams = null
        renderView = null
        renderParams = null
        lastTouchRect.setEmpty()
        touchableRegion.setEmpty()
        isAttached = false
        lifecycleOwner?.onDestroy()
        lifecycleOwner = null
    }

    private fun observeWindowUpdates() {
        uiScope?.launch {
            combine(
                stateEngine.uiState,
                settingsFlow,
                measuredExpandedHeightFlow
            ) { ui, settings, measuredH ->
                WindowLayoutKey(
                    mode = ui.mode,
                    primaryId = ui.primaryActivity?.id,
                    primaryClass = ui.primaryActivity?.let { it::class.simpleName },
                    isScreenOn = ui.isScreenOn,
                    isSuppressed = ui.isSuppressed,
                    isInlineReplyFocused = ui.isInlineReplyFocused,
                    enabled = settings.enabled,
                    idleDisplayMode = settings.idleDisplayMode,
                    showAlignmentGuide = settings.showAlignmentGuide,
                    anchorMode = settings.anchorMode,
                    detectedAnchor = settings.detectedAnchor,
                    cutoutPlacementMode = settings.cutoutPlacementMode,
                    cutoutBottomDp = settings.cutoutBottomDp,
                    cutoutTopDp = settings.cutoutTopDp,
                    cutoutEdgeMarginDp = settings.cutoutEdgeMarginDp,
                    cutoutWidthDp = settings.cutoutWidthDp,
                    offsetXDp = settings.offsetXDp,
                    offsetYDp = settings.offsetYDp,
                    compactWidthDp = settings.compactWidthDp,
                    maxCompactWidthDp = settings.maxCompactWidthDp,
                    compactHeightDp = settings.compactHeightDp,
                    wideExpandedCard = settings.wideExpandedCard,
                    expandedCardWidthPreset = settings.expandedCardWidthPreset,
                    expandedCardWidthDp = settings.expandedCardWidthDp,
                    expandedCardScale = settings.expandedCardScale,
                    expansionLayoutStyle = settings.expansionLayoutStyle,
                    hasMultiActivities = ui.activeActivities.size > 1,
                    measuredExpandedHeightDp = measuredH?.roundToInt()
                )
            }
                .distinctUntilChanged()
                .collect { key ->
                    applyWindowLayoutKey(key)
                }
        }
    }

    private fun applyWindowLayoutKey(key: WindowLayoutKey) {
        val rView = renderView ?: return
        val rParams = renderParams ?: return
        val proxy = touchProxyView ?: return
        val tParams = touchParams ?: return
        val settings = settingsFlow.value
        val ui = stateEngine.uiState.value

        val suppressed = key.isSuppressed || !key.enabled
        val idleOff = key.mode == IslandMode.IDLE && key.idleDisplayMode == IdleDisplayMode.OFF
        val showGuideOnly = !suppressed && idleOff && key.showAlignmentGuide
        val shouldHide = !key.isScreenOn || suppressed || (idleOff && !key.showAlignmentGuide)

        // True 0 FPS pause: stop Compose Choreographer entirely when hidden or screen off
        if (shouldHide) {
            rView.visibility = View.GONE
            proxy.visibility = View.GONE
            touchableRegion.setEmpty()
            if (isLifecycleResumed) {
                lifecycleOwner?.onPause()
                isLifecycleResumed = false
            }
            if (lastRenderInlineFocused) {
                lastRenderInlineFocused = false
                rParams.flags = baseRenderFlags(focusable = false)
                rParams.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING
                safeUpdateLayout(rView, rParams)
            }
            return
        }

        if (!isLifecycleResumed) {
            lifecycleOwner?.onResume()
            isLifecycleResumed = true
        }
        rView.visibility = View.VISIBLE

        // Toggle focusability on fixed MATCH_PARENT renderView ONLY when inline reply keyboard opens/closes
        val wantInlineFocus = key.mode == IslandMode.EXPANDED && key.isInlineReplyFocused
        if (wantInlineFocus != lastRenderInlineFocused) {
            lastRenderInlineFocused = wantInlineFocus
            rParams.flags = baseRenderFlags(focusable = wantInlineFocus)
            rParams.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING
            safeUpdateLayout(rView, rParams)
        }

        if (showGuideOnly || wantInlineFocus) {
            proxy.visibility = View.GONE
            touchableRegion.setEmpty()
            return
        }

        val dm = context.resources.displayMetrics
        val density = dm.density
        val screenWidthDp = (dm.widthPixels / density).coerceAtLeast(320f)
        val touchDp = IslandLayoutMath.computeTouchableRectDp(
            mode = key.mode,
            primary = ui.primaryActivity,
            settings = settings,
            screenWidthDp = screenWidthDp,
            measuredExpandedHeightDp = key.measuredExpandedHeightDp?.toFloat(),
            hasMultiActivities = key.hasMultiActivities
        )

        val newRect = Rect(
            (touchDp.leftDp * density).roundToInt().coerceIn(0, dm.widthPixels),
            (touchDp.topDp * density).roundToInt().coerceIn(0, dm.heightPixels),
            (touchDp.rightDp * density).roundToInt().coerceIn(0, dm.widthPixels),
            (touchDp.bottomDp * density).roundToInt().coerceIn(0, dm.heightPixels)
        )

        if (newRect.isEmpty) {
            proxy.visibility = View.GONE
            touchableRegion.setEmpty()
            return
        }

        touchableRegion.set(newRect)
        proxy.visibility = View.VISIBLE

        // Discrete-only touch proxy placement — NEVER called during animations or timers
        if (newRect != lastTouchRect) {
            lastTouchRect.set(newRect)
            tParams.x = newRect.left
            tParams.y = newRect.top
            tParams.width = newRect.width().coerceAtLeast(1)
            tParams.height = newRect.height().coerceAtLeast(1)
            safeUpdateLayout(proxy, tParams)
        }
    }

    private fun baseRenderFlags(focusable: Boolean): Int {
        var flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
            WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
            WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
        if (!focusable) {
            flags = flags or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        }
        return flags
    }

    private fun safeUpdateLayout(view: View, params: WindowManager.LayoutParams) {
        try {
            windowManager.updateViewLayout(view, params)
        } catch (_: Throwable) {
        }
    }

    private fun safeRemoveView(view: View) {
        try {
            windowManager.removeViewImmediate(view)
        } catch (_: Throwable) {
            try {
                windowManager.removeView(view)
            } catch (_: Throwable) {
            }
        }
    }
}
