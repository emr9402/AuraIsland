package com.auraisland.app.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.graphics.Rect
import android.os.Build
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityWindowInfo
import com.auraisland.app.AuraIslandApp
import com.auraisland.overlay.IslandWindowManager

/**
 * Primary Dynamic Island host using TYPE_ACCESSIBILITY_OVERLAY.
 * Handles fullscreen video/game auto-hide, screenshot, and lock screen global actions.
 */
class AuraAccessibilityService : AccessibilityService() {

    private var windowManager: IslandWindowManager? = null
    private var eventReceiver: SystemEventReceiver? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        val container = (application as AuraIslandApp).container

        // Bind global actions (screenshot / lock screen) to GestureActionExecutor
        container.gestureExecutor.onTakeScreenshot = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT)
            } else {
                false
            }
        }
        container.gestureExecutor.onLockScreen = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
            } else {
                false
            }
        }

        // Stop fallback service if running so we never double-render
        stopService(Intent(this, OverlayFallbackService::class.java))

        val manager = IslandWindowManager(
            context = this,
            useAccessibilityOverlay = true,
            stateEngine = container.stateEngine,
            settingsFlow = container.settingsRepository.settings,
            bitmapCache = container.bitmapCache,
            mediaMonitor = container.mediaMonitor,
            notificationActions = container.notificationActions,
            gestureExecutor = container.gestureExecutor,
            stopwatchController = container.stopwatchController
        )
        manager.attach()
        windowManager = manager

        val receiver = SystemEventReceiver(container.stateEngine, container.settingsRepository)
        receiver.register(this)
        eventReceiver = receiver

        isRunning = true
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val container = (application as AuraIslandApp).container
        if (!container.settingsRepository.settings.value.hideInFullscreen) {
            container.stateEngine.setFullscreenSuppressed(false)
            return
        }

        val pkg = event.packageName?.toString().orEmpty()
        if (pkg == packageName) {
            container.stateEngine.setFullscreenSuppressed(false)
            return
        }

        // Detect fullscreen video/game windows by checking if any status bar window is hidden
        val isFullscreen = detectFullscreenFromWindows()
        container.stateEngine.setFullscreenSuppressed(isFullscreen)
    }

    private fun detectFullscreenFromWindows(): Boolean {
        return try {
            val allWindows = windows ?: return false
            val dm = resources.displayMetrics
            val screenRect = Rect(0, 0, dm.widthPixels, dm.heightPixels)

            var statusBarVisible = false
            var appCoversFullHeight = false
            for (win in allWindows) {
                if (win.type == AccessibilityWindowInfo.TYPE_SYSTEM) {
                    val b = Rect()
                    win.getBoundsInScreen(b)
                    if (b.top <= 10 && b.height() in 20..(dm.heightPixels / 6)) {
                        statusBarVisible = true
                    }
                } else if (win.type == AccessibilityWindowInfo.TYPE_APPLICATION && win.isActive) {
                    val b = Rect()
                    win.getBoundsInScreen(b)
                    if (b.top <= 2 && b.bottom >= screenRect.bottom - 2 && b.width() >= screenRect.width() - 4) {
                        appCoversFullHeight = true
                    }
                }
            }
            appCoversFullHeight && !statusBarVisible
        } catch (_: Throwable) {
            false
        }
    }

    override fun onInterrupt() {
        // No continuous loops to interrupt
    }

    override fun onDestroy() {
        isRunning = false
        val container = (application as? AuraIslandApp)?.container
        container?.gestureExecutor?.onTakeScreenshot = null
        container?.gestureExecutor?.onLockScreen = null
        eventReceiver?.unregister(this)
        eventReceiver = null
        windowManager?.detach()
        windowManager = null
        super.onDestroy()
    }

    companion object {
        @Volatile
        var isRunning: Boolean = false
            private set
    }
}
