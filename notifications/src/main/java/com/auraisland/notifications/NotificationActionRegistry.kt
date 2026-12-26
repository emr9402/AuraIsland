package com.auraisland.notifications

import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.os.Bundle
import java.util.concurrent.ConcurrentHashMap

/**
 * In-memory registry holding PendingIntents and RemoteInput for active notifications,
 * inline quick reply (WhatsApp/Telegram/SMS), and direct call answer/decline.
 */
class NotificationActionRegistry {

    data class StoredActions(
        val contentIntent: PendingIntent? = null,
        val actionIntents: List<PendingIntent> = emptyList(),
        val answerIntent: PendingIntent? = null,
        val declineIntent: PendingIntent? = null,
        val replyAction: Pair<PendingIntent, RemoteInput>? = null
    )

    private val registry = ConcurrentHashMap<String, StoredActions>()

    fun put(notificationKey: String, actions: StoredActions) {
        if (registry.size > 64) {
            val oldest = registry.keys.firstOrNull()
            if (oldest != null) registry.remove(oldest)
        }
        registry[notificationKey] = actions
    }

    fun get(notificationKey: String): StoredActions? = registry[notificationKey]

    fun remove(notificationKey: String) {
        registry.remove(notificationKey)
    }

    fun clear() {
        registry.clear()
    }

    fun openContent(notificationKey: String): Boolean {
        val intent = registry[notificationKey]?.contentIntent ?: return false
        return try {
            intent.send()
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun triggerAction(notificationKey: String, index: Int): Boolean {
        val intent = registry[notificationKey]?.actionIntents?.getOrNull(index) ?: return false
        return try {
            intent.send()
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun sendQuickReply(context: Context, notificationKey: String, replyText: String): Boolean {
        val text = replyText.trim()
        if (text.isEmpty()) return false
        val pair = registry[notificationKey]?.replyAction ?: return false
        val (pendingIntent, remoteInput) = pair
        return try {
            val fillInIntent = Intent()
            val results = Bundle().apply {
                putCharSequence(remoteInput.resultKey, text)
            }
            RemoteInput.addResultsToIntent(arrayOf(remoteInput), fillInIntent, results)
            pendingIntent.send(context, 0, fillInIntent)
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun answerCall(notificationKey: String): Boolean {
        val intent = registry[notificationKey]?.answerIntent ?: return false
        return try {
            intent.send()
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun declineCall(notificationKey: String): Boolean {
        val intent = registry[notificationKey]?.declineIntent ?: return false
        return try {
            intent.send()
            true
        } catch (_: Throwable) {
            false
        }
    }
}
