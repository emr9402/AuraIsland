package com.auraisland.app.service

import android.content.ComponentName
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.auraisland.app.AuraIslandApp
import com.auraisland.core.model.LiveActivity

/**
 * Listens for all notifications & call events, respects excluded app filter,
 * auto-expand preference, and optional heads-up suppression.
 */
class AuraNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        isConnected = true
        val container = (application as AuraIslandApp).container
        container.mediaMonitor.start(ComponentName(this, AuraNotificationListenerService::class.java))
    }

    override fun onListenerDisconnected() {
        isConnected = false
        val container = (application as? AuraIslandApp)?.container
        container?.mediaMonitor?.stop()
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val container = (application as AuraIslandApp).container
        val settings = container.settingsRepository.settings.value
        if (!settings.enabled || !settings.enableAllModules || !settings.enableNotifications) return

        val parsed = container.notificationParser.parse(
            sbn = sbn,
            loadAvatars = settings.showAvatars,
            excludedPackages = settings.excludedNotificationPackages,
            showSystemNotifications = settings.showSystemNotifications
        ) ?: return

        when (parsed) {
            is LiveActivity.CallActivity -> {
                if (settings.enableCalls) {
                    container.stateEngine.postActivity(parsed, autoExpand = parsed.isIncoming)
                }
            }
            is LiveActivity.NotificationActivity -> {
                container.stateEngine.postActivity(
                    activity = parsed,
                    autoDismissAfterMs = 6_000L,
                    autoExpand = settings.autoExpandOnMessage
                )
                if (settings.suppressSystemHeadsUp) {
                    try {
                        snoozeNotification(sbn.key, 1_500L)
                    } catch (_: Throwable) {
                    }
                }
            }
            else -> container.stateEngine.postActivity(parsed, autoDismissAfterMs = 4_500L)
        }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val container = (application as AuraIslandApp).container
        container.notificationActions.remove(sbn.key)
        container.stateEngine.removeActivity("call_${sbn.key}")
        container.stateEngine.removeActivity("notif_${sbn.key}")
    }

    companion object {
        @Volatile
        var isConnected: Boolean = false
            private set
    }
}
