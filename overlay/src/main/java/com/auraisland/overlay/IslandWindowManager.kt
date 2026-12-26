package com.auraisland.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.auraisland.core.cache.BitmapLruCache
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.IslandMode
import com.auraisland.core.model.IslandThemeStyle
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
 * Supports TYPE_ACCESSIBILITY_OVERLAY (primary) and TYPE_APPLICATION_OVERLAY (fallback).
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
    private val lifecycleOwner = OverlayLifecycleOwner()
    private val uiScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var composeView: ComposeView? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var isAttached = false

    fun attach() {
        if (isAttached) return
        lifecycleOwner.onCreate()

        val windowType = if (useAccessibilityOverlay) {
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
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
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeViewModelStoreOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)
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
            lifecycleOwner.onResume()
            observeWindowUpdates()
        } catch (_: Throwable) {
            lifecycleOwner.onDestroy()
        }
    }

    fun detach() {
        if (!isAttached) return
        uiScope.cancel()
        lifecycleOwner.onPause()
        composeView?.let { view ->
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
        lifecycleOwner.onDestroy()
    }

    private fun observeWindowUpdates() {
        uiScope.launch {
            combine(stateEngine.uiState, settingsFlow) { ui, settings ->
                Triple(ui.mode, ui.isFullscreenSuppressed || !ui.isScreenOn, settings.themeStyle)
            }.collect { (mode, suppressed, themeStyle) ->
                val view = composeView ?: return@collect
                val params = layoutParams ?: return@collect

                val shouldHide = suppressed || !settingsFlow.value.enabled
                view.visibility = if (shouldHide) View.GONE else View.VISIBLE

                // Make non-interactive when completely idle to keep touch latency zero
                val baseFlags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                    WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED

                val nextFlags = if (mode == IslandMode.IDLE && settingsFlow.value.hideWhenIdle) {
                    baseFlags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                } else {
                    baseFlags
                }

                // Enable real cross-window blur behind on Android 12+ for Frosted Glass
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val wantBlur = themeStyle == IslandThemeStyle.FROSTED_GLASS &&
                        mode == IslandMode.EXPANDED &&
                        !shouldHide
                    params.blurBehindRadius = if (wantBlur) 28 else 0
                    val blurFlags = if (wantBlur) {
                        nextFlags or WindowManager.LayoutParams.FLAG_BLUR_BEHIND
                    } else {
                        nextFlags and WindowManager.LayoutParams.FLAG_BLUR_BEHIND.inv()
                    }
                    params.flags = blurFlags
                } else {
                    params.flags = nextFlags
                }

                try {
                    windowManager.updateViewLayout(view, params)
                } catch (_: Throwable) {
                }
            }
        }
    }
}
