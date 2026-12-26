package com.auraisland.app.service

import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.os.Build
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityWindowInfo
import com.auraisland.app.AuraIslandApp
import com.auraisland.overlay.IslandWindowManager

/**
 * Primary Dynamic Island host using TYPE_ACCESSIBILITY_OVERLAY.
 * Handles:
 * - Fullscreen video/game auto-hide
 * - Notification shade / Quick Settings open auto-hide
 * - Samsung Now Bar / Xiaomi HyperIsland / system live chip temporary hide
 * - System Reduce Motion detection
 * - Screenshot & Lock Screen global actions
 */
class AuraAccessibilityService : AccessibilityService() {

    private var windowManager: IslandWindowManager? = null
    private var eventReceiver: SystemEventReceiver? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        val container = (application as AuraIslandApp).container

        container.gestureExecutor.onTakeScreenshot = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                performGlobalAction(GLOBAL_ACTION_TAKE_SCREENSHOT)
            } else false
        }
        container.gestureExecutor.onLockScreen = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
            } else false
        }

        // Stop fallback service if running so we never double-render
        stopService(Intent(this, OverlayFallbackService::class.java))

        // Sync system Reduce Motion scale
        syncReduceMotion(container)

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
        val settings = container.settingsRepository.settings.value

        syncReduceMotion(container)
        val km = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        container.stateEngine.setLocked(km?.isKeyguardLocked == true, settings.showOnLockScreen)

        val pkg = event.packageName?.toString().orEmpty()
        val cls = event.className?.toString().orEmpty()

        // Notification shade / Quick Settings detection
        if (settings.hideWhenNotificationShadeOpen) {
            val isShade = pkg == "com.android.systemui" && (
                cls.contains("NotificationShade", ignoreCase = true) ||
                    cls.contains("QuickSettings", ignoreCase = true) ||
                    cls.contains("PanelView", ignoreCase = true) ||
                    cls.contains("ShadeWindow", ignoreCase = true)
                )
            container.stateEngine.setShadeSuppressed(isShade)
        } else {
            container.stateEngine.setShadeSuppressed(false)
        }

        // Samsung Now Bar / Xiaomi HyperIsland / system live chip detection
        if (settings.hideOnSystemLiveChip) {
            val isLiveChip = (pkg == "com.android.systemui" || pkg.contains("nowbar", ignoreCase = true)) && (
                cls.contains("NowBar", ignoreCase = true) ||
                    cls.contains("LiveChip", ignoreCase = true) ||
                    cls.contains("HyperIsland", ignoreCase = true) ||
                    cls.contains("OngoingChip", ignoreCase = true) ||
                    cls.contains("Capsules", ignoreCase = true)
                )
            container.stateEngine.setSystemChipSuppressed(isLiveChip)
        } else {
            container.stateEngine.setSystemChipSuppressed(false)
        }

        if (!settings.hideInFullscreen || pkg == packageName) {
            container.stateEngine.setFullscreenSuppressed(false)
            return
        }

        container.stateEngine.setFullscreenSuppressed(detectFullscreenFromWindows())
    }

    private fun syncReduceMotion(container: com.auraisland.app.AuraContainer) {
        val scale = try {
            Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        } catch (_: Throwable) {
            1f
        }
        container.stateEngine.setReduceMotion(scale == 0f)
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
