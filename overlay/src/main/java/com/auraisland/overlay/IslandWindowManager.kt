package com.auraisland.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PixelFormat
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
import com.auraisland.core.model.AnchorMode
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.CardThemeStyle
import com.auraisland.core.model.IdleDisplayMode
import com.auraisland.core.model.IslandMode
import com.auraisland.core.model.PillThemeStyle
import com.auraisland.core.state.IslandStateEngine
import com.auraisland.core.timer.StopwatchTimerController
import com.auraisland.media.MediaSessionMonitor
import com.auraisland.notifications.NotificationActionRegistry
import com.auraisland.overlay.ui.IslandOverlayRoot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Hosts the hardware-accelerated Jetpack Compose Dynamic Island overlay via WindowManager.
 * Handles:
 * - Anchor-aware positioning (LEFT_EDGE for Huawei P40/P40 Pro, RIGHT_EDGE, CENTER)
 * - 3 Idle Display Modes (PILL visible, HIDDEN invisible-but-touchable, OFF completely disabled)
 * - Tap-outside-to-collapse via FLAG_WATCH_OUTSIDE_TOUCH
 * - Inline Quick Reply keyboard focus switching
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

    private var composeView: ComposeView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var isAttached = false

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

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 0
            layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            } else {
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        layoutParams = params

        val view = ComposeView(context).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setViewTreeLifecycleOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            // Tap anywhere outside the expanded card to smoothly collapse it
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
                    stopwatchController = stopwatchController
                )
            }
        }

        try {
            windowManager.addView(view, params)
            composeView = view
            isAttached = true
            owner.onResume()
            observeWindowUpdates()
        } catch (_: Throwable) {
            uiScope?.cancel()
            uiScope = null
            owner.onDestroy()
            lifecycleOwner = null
        }
    }

    fun detach() {
        if (!isAttached) return
        uiScope?.cancel()
        uiScope = null
        lifecycleOwner?.onPause()
        composeView?.let { view ->
            view.setOnTouchListener(null)
            try {
                windowManager.removeViewImmediate(view)
            } catch (_: Throwable) {
                try {
                    windowManager.removeView(view)
                } catch (_: Throwable) {
                }
            }
        }
        composeView = null
        layoutParams = null
        isAttached = false
        lifecycleOwner?.onDestroy()
        lifecycleOwner = null
    }

    private fun observeWindowUpdates() {
        uiScope?.launch {
            combine(stateEngine.uiState, settingsFlow) { ui, settings ->
                Pair(ui, settings)
            }.collect { (ui, settings) ->
                val view = composeView ?: return@collect
                val params = layoutParams ?: return@collect

                val suppressed = ui.isSuppressed || !settings.enabled
                val idleOff = ui.mode == IslandMode.IDLE && settings.idleDisplayMode == IdleDisplayMode.OFF
                val shouldHide = suppressed || idleOff
                view.visibility = if (shouldHide) View.GONE else View.VISIBLE

                val wantFocusable = ui.mode == IslandMode.EXPANDED && ui.isInlineReplyFocused
                var flags = WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                    WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED

                if (!wantFocusable) {
                    flags = flags or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                } else {
                    params.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN or
                        WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
                }

                if (shouldHide) {
                    flags = flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                }

                val density = context.resources.displayMetrics.density
                val anchor = settings.resolvedAnchor()
                if (ui.mode == IslandMode.EXPANDED) {
                    params.width = WindowManager.LayoutParams.MATCH_PARENT
                    params.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                    params.x = 0 // Always center expanded cards cleanly
                } else {
                    params.width = WindowManager.LayoutParams.WRAP_CONTENT
                    params.gravity = when (anchor) {
                        AnchorMode.LEFT_EDGE -> Gravity.TOP or Gravity.START
                        AnchorMode.RIGHT_EDGE -> Gravity.TOP or Gravity.END
                        else -> Gravity.TOP or Gravity.CENTER_HORIZONTAL
                    }
                    params.x = if (anchor == AnchorMode.CENTER) (settings.offsetXDp * density).toInt() else 0
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val isGlassCard = settings.cardTheme in listOf(
                        CardThemeStyle.CRYSTAL_GLASS,
                        CardThemeStyle.DARK_TRANSLUCENT,
                        CardThemeStyle.DEONIT_DESIGN,
                        CardThemeStyle.CUSTOM_STUDIO
                    ) || (settings.cardTheme == CardThemeStyle.MATCH_PILL &&
                        (settings.pillTheme == PillThemeStyle.FLUID_GLASS || settings.pillTheme == PillThemeStyle.GLASS_EDGE))
                    val wantBlur = ui.mode == IslandMode.EXPANDED && isGlassCard && !shouldHide
                    params.blurBehindRadius = if (wantBlur) 38 else 0
                    flags = if (wantBlur) {
                        flags or WindowManager.LayoutParams.FLAG_BLUR_BEHIND
                    } else {
                        flags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND.inv()
                    }
                }
                params.flags = flags

                try {
                    windowManager.updateViewLayout(view, params)
                } catch (_: Throwable) {
                }
            }
        }
    }
}
