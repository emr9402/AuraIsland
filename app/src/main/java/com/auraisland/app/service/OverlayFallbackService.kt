package com.auraisland.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.provider.Settings
import androidx.core.app.NotificationCompat
import com.auraisland.app.AuraIslandApp
import com.auraisland.app.R
import com.auraisland.overlay.IslandWindowManager

/**
 * Fallback foreground service hosting the Dynamic Island via SYSTEM_ALERT_WINDOW
 * when the user prefers not to enable AccessibilityService.
 */
class OverlayFallbackService : Service() {

    private var windowManager: IslandWindowManager? = null
    private var eventReceiver: SystemEventReceiver? = null

    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }

        createNotificationChannel()
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle(getString(R.string.fallback_notification_title))
            .setContentText(getString(R.string.fallback_notification_text))
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        startForeground(NOTIFICATION_ID, notification)

        val container = (application as AuraIslandApp).container
        val manager = IslandWindowManager(
            context = this,
            useAccessibilityOverlay = false,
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
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onDestroy() {
        eventReceiver?.unregister(this)
        eventReceiver = null
        windowManager?.detach()
        windowManager = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.fallback_channel_name),
            NotificationManager.IMPORTANCE_LOW
        )
        val nm = getSystemService(NotificationManager::class.java)
        nm?.createNotificationChannel(channel)
    }

    companion object {
        private const val CHANNEL_ID = "aura_island_fallback"
        private const val NOTIFICATION_ID = 1001
    }
}
