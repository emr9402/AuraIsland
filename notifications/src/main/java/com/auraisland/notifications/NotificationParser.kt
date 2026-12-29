package com.auraisland.notifications

import android.app.Notification
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Icon
import android.os.Build
import android.os.SystemClock
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import com.auraisland.core.cache.BitmapLruCache
import com.auraisland.core.color.ColorExtractor
import com.auraisland.core.model.LiveActivity

/**
 * Pure Kotlin filtering rules for notifications (unit testable without Robolectric).
 */
object NotificationFilter {

    private val SYSTEM_PACKAGES = setOf(
        "android",
        "com.android.systemui",
        "com.samsung.android.app.smartcapture",
        "com.sec.android.app.screenshot",
        "com.android.providers.downloads"
    )

    fun isSystemPackage(packageName: String): Boolean = SYSTEM_PACKAGES.contains(packageName)

    fun shouldIgnore(
        packageName: String,
        selfPackageName: String,
        isGroupSummary: Boolean,
        isOngoing: Boolean,
        isCallCategory: Boolean,
        isMediaCategory: Boolean,
        hasTitleOrText: Boolean,
        excludedPackages: Set<String> = emptySet(),
        showSystemNotifications: Boolean = false
    ): Boolean {
        if (packageName == selfPackageName) return true
        if (!showSystemNotifications && isSystemPackage(packageName)) return true
        if (excludedPackages.contains(packageName)) return true
        if (isGroupSummary) return true
        if (isMediaCategory) return true // Handled richly by MediaSessionMonitor
        if (isOngoing && !isCallCategory) return true
        if (!hasTitleOrText && !isCallCategory) return true
        return false
    }

    fun isAnswerActionLabel(label: String): Boolean {
        val l = label.lowercase()
        return l.contains("answer") || l.contains("accept") ||
            l.contains("cevapla") || l.contains("yanıtla") || l.contains("kabul") || l.contains("aç")
    }

    fun isDeclineActionLabel(label: String): Boolean {
        val l = label.lowercase()
        return l.contains("decline") || l.contains("reject") || l.contains("hang up") ||
            l.contains("end") || l.contains("reddet") || l.contains("kapat") || l.contains("sonlandır")
    }
}

class NotificationParser(
    private val context: Context,
    private val bitmapCache: BitmapLruCache,
    private val actionRegistry: NotificationActionRegistry
) {
    private val packageManager: PackageManager = context.packageManager

    fun parse(
        sbn: StatusBarNotification,
        loadAvatars: Boolean = true,
        excludedPackages: Set<String> = emptySet(),
        showSystemNotifications: Boolean = false
    ): LiveActivity? {
        val notification = sbn.notification ?: return null
        val extras = notification.extras ?: return null
        val pkg = sbn.packageName ?: return null

        val isGroupSummary = (notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0
        val isOngoing = sbn.isOngoing
        val isCall = notification.category == Notification.CATEGORY_CALL
        val isMedia = notification.category == Notification.CATEGORY_TRANSPORT ||
            extras.containsKey(Notification.EXTRA_MEDIA_SESSION)

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.trim().orEmpty()

        if (NotificationFilter.shouldIgnore(
                packageName = pkg,
                selfPackageName = context.packageName,
                isGroupSummary = isGroupSummary,
                isOngoing = isOngoing,
                isCallCategory = isCall,
                isMediaCategory = isMedia,
                hasTitleOrText = title.isNotEmpty() || text.isNotEmpty() || bigText.isNotEmpty(),
                excludedPackages = excludedPackages,
                showSystemNotifications = showSystemNotifications
            )
        ) {
            return null
        }

        val appName = resolveAppName(pkg)
        val appIconKey = "app_icon_$pkg"
        var appIconBitmap = bitmapCache.get(appIconKey)
        if (appIconBitmap == null) {
            appIconBitmap = loadAppIconBitmap(pkg)?.let { bitmapCache.put(appIconKey, it) }
        }

        val dominantColor = ColorExtractor.extractDominantColor(
            bitmap = appIconBitmap,
            notificationColor = notification.color,
            packageName = pkg,
            preferBitmapOverBrand = false
        )

        // Extract MessagingStyle sender & group profile photos (WhatsApp, Telegram, Instagram, SMS)
        var senderName: String? = null
        var groupName: String? = null
        var isGroup = false
        var messageText = bigText.ifEmpty { text }
        var avatarKey: String? = null

        val messagingStyle = NotificationCompat.MessagingStyle.extractMessagingStyleFromNotification(notification)
        if (messagingStyle != null) {
            isGroup = messagingStyle.isGroupConversation
            groupName = messagingStyle.conversationTitle?.toString()?.takeIf { it.isNotBlank() }
            val latestMessage = messagingStyle.messages.lastOrNull()
            if (latestMessage != null) {
                senderName = latestMessage.person?.name?.toString()?.takeIf { it.isNotBlank() }
                messageText = latestMessage.text?.toString()?.takeIf { it.isNotBlank() } ?: messageText
                if (loadAvatars) {
                    val senderBmp = extractIconCompatBitmap(latestMessage.person?.icon)
                    if (senderBmp != null) {
                        val key = "avatar_${sbn.key}_${senderName.orEmpty().hashCode()}"
                        bitmapCache.put(key, senderBmp)
                        avatarKey = key
                    }
                }
            }
        }

        // Fallback to EXTRA_LARGE_ICON / getLargeIcon() (captures group PPs and contact avatars)
        if (avatarKey == null && loadAvatars) {
            val largeBmp = extractLargeIconBitmap(notification)
            if (largeBmp != null) {
                val key = "large_${sbn.key}"
                bitmapCache.put(key, largeBmp)
                avatarKey = key
            }
        }

        // Store PendingIntents & RemoteInput cleanly in memory
        val actions = notification.actions?.toList().orEmpty()
        var answerIntent: android.app.PendingIntent? = null
        var declineIntent: android.app.PendingIntent? = null
        var replyAction: Pair<android.app.PendingIntent, android.app.RemoteInput>? = null
        val normalActionLabels = mutableListOf<String>()
        val normalActionIntents = mutableListOf<android.app.PendingIntent>()

        actions.forEach { action ->
            val label = action.title?.toString()?.trim().orEmpty()
            val intent = action.actionIntent
            val remoteInput = action.remoteInputs?.firstOrNull()
            if (intent != null && remoteInput != null && replyAction == null) {
                replyAction = intent to remoteInput
            }
            if (intent != null && label.isNotEmpty()) {
                if (isCall && answerIntent == null && NotificationFilter.isAnswerActionLabel(label)) {
                    answerIntent = intent
                } else if (isCall && declineIntent == null && NotificationFilter.isDeclineActionLabel(label)) {
                    declineIntent = intent
                } else {
                    normalActionLabels += label
                    normalActionIntents += intent
                }
            }
        }

        actionRegistry.put(
            sbn.key,
            NotificationActionRegistry.StoredActions(
                contentIntent = notification.contentIntent,
                actionIntents = normalActionIntents,
                answerIntent = answerIntent,
                declineIntent = declineIntent,
                replyAction = replyAction
            )
        )

        if (isCall) {
            return LiveActivity.CallActivity(
                id = "call_${sbn.key}",
                key = sbn.key,
                callerName = title.ifEmpty { senderName ?: appName },
                subtitle = messageText.ifEmpty {
                    if (pkg.contains("whatsapp", ignoreCase = true)) "WhatsApp sesli arama"
                    else if (answerIntent != null) "Gelen Arama"
                    else "Arama Sürüyor"
                },
                appName = appName,
                packageName = pkg,
                avatarKey = avatarKey,
                isIncoming = answerIntent != null,
                startedAtElapsedMs = SystemClock.elapsedRealtime(),
                canAnswer = answerIntent != null,
                canDecline = declineIntent != null
            )
        }

        val hasQuickReply = actions.any { it.remoteInputs?.isNotEmpty() == true }
        return LiveActivity.NotificationActivity(
            id = "notif_${sbn.key}",
            key = sbn.key,
            packageName = pkg,
            appName = appName,
            senderName = senderName ?: title.takeIf { it.isNotBlank() && it != groupName },
            groupName = groupName ?: if (isGroup) title else null,
            messageText = messageText.ifEmpty { title },
            isGroup = isGroup,
            avatarKey = avatarKey,
            appIconKey = if (appIconBitmap != null) appIconKey else null,
            dominantColorArgb = dominantColor,
            hasQuickReply = hasQuickReply,
            actionLabels = normalActionLabels.take(2)
        )
    }

    private fun resolveAppName(packageName: String): String {
        return try {
            val info = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(info).toString()
        } catch (_: Throwable) {
            packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }
        }
    }

    private fun loadAppIconBitmap(packageName: String): Bitmap? {
        return try {
            val drawable = packageManager.getApplicationIcon(packageName)
            if (drawable is BitmapDrawable && drawable.bitmap != null) {
                BitmapLruCache.downscaleToMax128(drawable.bitmap)
            } else {
                val bmp = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                drawable.setBounds(0, 0, 96, 96)
                drawable.draw(canvas)
                bmp
            }
        } catch (_: Throwable) {
            null
        }
    }

    private fun extractLargeIconBitmap(notification: Notification): Bitmap? {
        return try {
            val icon: Icon? = notification.getLargeIcon()
            val drawable = icon?.loadDrawable(context)
            if (drawable != null) {
                if (drawable is BitmapDrawable && drawable.bitmap != null) {
                    return BitmapLruCache.downscaleToMax128(drawable.bitmap)
                }
                val bmp = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                drawable.setBounds(0, 0, 96, 96)
                drawable.draw(canvas)
                return bmp
            }
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                @Suppress("DEPRECATION")
                notification.largeIcon?.let { BitmapLruCache.downscaleToMax128(it) }
            } else {
                null
            }
        } catch (_: Throwable) {
            null
        }
    }

    private fun extractIconCompatBitmap(icon: androidx.core.graphics.drawable.IconCompat?): Bitmap? {
        if (icon == null) return null
        return try {
            val drawable = icon.loadDrawable(context) ?: return null
            if (drawable is BitmapDrawable && drawable.bitmap != null) {
                BitmapLruCache.downscaleToMax128(drawable.bitmap)
            } else {
                val bmp = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                drawable.setBounds(0, 0, 96, 96)
                drawable.draw(canvas)
                bmp
            }
        } catch (_: Throwable) {
            null
        }
    }
}
