package com.auraisland.notifications

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationFilterTest {

    @Test
    fun shouldIgnore_filtersSelfSummaryMediaAndOngoingNonCall() {
        assertTrue(
            NotificationFilter.shouldIgnore(
                packageName = "com.auraisland.app",
                selfPackageName = "com.auraisland.app",
                isGroupSummary = false,
                isOngoing = false,
                isCallCategory = false,
                isMediaCategory = false,
                hasTitleOrText = true
            )
        )
        assertTrue(
            NotificationFilter.shouldIgnore(
                packageName = "com.whatsapp",
                selfPackageName = "com.auraisland.app",
                isGroupSummary = true,
                isOngoing = false,
                isCallCategory = false,
                isMediaCategory = false,
                hasTitleOrText = true
            )
        )
        assertTrue(
            NotificationFilter.shouldIgnore(
                packageName = "com.spotify.music",
                selfPackageName = "com.auraisland.app",
                isGroupSummary = false,
                isOngoing = true,
                isCallCategory = false,
                isMediaCategory = true,
                hasTitleOrText = true
            )
        )
        assertFalse(
            NotificationFilter.shouldIgnore(
                packageName = "com.whatsapp",
                selfPackageName = "com.auraisland.app",
                isGroupSummary = false,
                isOngoing = true,
                isCallCategory = true,
                isMediaCategory = false,
                hasTitleOrText = true
            )
        )
        assertFalse(
            NotificationFilter.shouldIgnore(
                packageName = "com.whatsapp",
                selfPackageName = "com.auraisland.app",
                isGroupSummary = false,
                isOngoing = false,
                isCallCategory = false,
                isMediaCategory = false,
                hasTitleOrText = true
            )
        )
    }

    @Test
    fun callActionLabels_recognizedInTurkishAndEnglish() {
        assertTrue(NotificationFilter.isAnswerActionLabel("Cevapla"))
        assertTrue(NotificationFilter.isAnswerActionLabel("Answer"))
        assertTrue(NotificationFilter.isDeclineActionLabel("Reddet"))
        assertTrue(NotificationFilter.isDeclineActionLabel("Decline"))
    }

    @Test
    fun shouldIgnore_respectsShowSystemNotificationsToggle() {
        assertTrue(
            NotificationFilter.shouldIgnore(
                packageName = "android",
                selfPackageName = "com.auraisland.app",
                isGroupSummary = false,
                isOngoing = false,
                isCallCategory = false,
                isMediaCategory = false,
                hasTitleOrText = true,
                showSystemNotifications = false
            )
        )
        assertTrue(
            NotificationFilter.shouldIgnore(
                packageName = "com.android.systemui",
                selfPackageName = "com.auraisland.app",
                isGroupSummary = false,
                isOngoing = false,
                isCallCategory = false,
                isMediaCategory = false,
                hasTitleOrText = true,
                showSystemNotifications = false
            )
        )
        assertFalse(
            NotificationFilter.shouldIgnore(
                packageName = "com.android.systemui",
                selfPackageName = "com.auraisland.app",
                isGroupSummary = false,
                isOngoing = false,
                isCallCategory = false,
                isMediaCategory = false,
                hasTitleOrText = true,
                showSystemNotifications = true
            )
        )
    }
}
