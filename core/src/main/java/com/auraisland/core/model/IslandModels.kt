package com.auraisland.core.model

enum class IslandMode {
    IDLE,
    COMPACT,
    MINIMAL,
    EXPANDED
}

enum class RingerState {
    SILENT,
    VIBRATE,
    NORMAL
}

sealed interface LiveActivity {
    val id: String
    val priority: Int
    val accentColorArgb: Long
    val timestampMs: Long
    val isPersistent: Boolean

    data class ChargingActivity(
        override val id: String = "charging",
        val level: Int,
        val isCharging: Boolean,
        val isFastCharging: Boolean,
        val estimatedWatts: Int? = null,
        val isLowBattery: Boolean = false,
        val animationStyle: ChargingAnimationStyle = ChargingAnimationStyle.FLUID_WAVE,
        override val timestampMs: Long = System.currentTimeMillis()
    ) : LiveActivity {
        override val priority: Int = if (isLowBattery && !isCharging) 75 else 65
        override val accentColorArgb: Long
            get() = when {
                isLowBattery && !isCharging -> 0xFFFF3B30
                level <= 20 && !isCharging -> 0xFFFF9500
                isFastCharging -> 0xFF30D158
                else -> 0xFF34C759
            }
        override val isPersistent: Boolean = isCharging
    }

    data class MediaActivity(
        override val id: String = "media",
        val packageName: String,
        val title: String,
        val artist: String,
        val albumArtKey: String? = null,
        val isPlaying: Boolean,
        val durationMs: Long,
        val positionMs: Long,
        val positionUpdatedAtElapsedMs: Long,
        val dominantColorArgb: Long = 0xFF30D158,
        override val timestampMs: Long = System.currentTimeMillis()
    ) : LiveActivity {
        override val priority: Int = if (isPlaying) 40 else 25
        override val accentColorArgb: Long = dominantColorArgb
        override val isPersistent: Boolean = true
    }

    data class NotificationActivity(
        override val id: String,
        val key: String,
        val packageName: String,
        val appName: String,
        val senderName: String?,
        val groupName: String?,
        val messageText: String,
        val isGroup: Boolean = false,
        val avatarKey: String? = null,
        val appIconKey: String? = null,
        val dominantColorArgb: Long = 0xFF0A84FF,
        val hasQuickReply: Boolean = false,
        val actionLabels: List<String> = emptyList(),
        override val timestampMs: Long = System.currentTimeMillis()
    ) : LiveActivity {
        override val priority: Int = 80
        override val accentColorArgb: Long = dominantColorArgb
        override val isPersistent: Boolean = false
    }

    data class CallActivity(
        override val id: String,
        val key: String,
        val callerName: String,
        val subtitle: String,
        val avatarKey: String? = null,
        val isIncoming: Boolean,
        val startedAtElapsedMs: Long,
        val canAnswer: Boolean = false,
        val canDecline: Boolean = false,
        override val timestampMs: Long = System.currentTimeMillis()
    ) : LiveActivity {
        override val priority: Int = 100
        override val accentColorArgb: Long = if (isIncoming) 0xFF34C759 else 0xFF30D158
        override val isPersistent: Boolean = true
    }

    data class TimerActivity(
        override val id: String = "timer",
        val label: String,
        val endAtElapsedMs: Long,
        val totalDurationMs: Long,
        val remainingMsWhenPaused: Long,
        val isRunning: Boolean,
        override val timestampMs: Long = System.currentTimeMillis()
    ) : LiveActivity {
        override val priority: Int = 55
        override val accentColorArgb: Long = 0xFFFF9F0A
        override val isPersistent: Boolean = true
    }

    data class StopwatchActivity(
        override val id: String = "stopwatch",
        val startedAtElapsedMs: Long,
        val accumulatedMs: Long,
        val isRunning: Boolean,
        val laps: List<Long> = emptyList(),
        override val timestampMs: Long = System.currentTimeMillis()
    ) : LiveActivity {
        override val priority: Int = 50
        override val accentColorArgb: Long = 0xFFFF9500
        override val isPersistent: Boolean = true
    }

    data class BluetoothActivity(
        override val id: String = "bluetooth",
        val deviceName: String,
        val batteryLevel: Int? = null,
        val isConnected: Boolean = true,
        override val timestampMs: Long = System.currentTimeMillis()
    ) : LiveActivity {
        override val priority: Int = 60
        override val accentColorArgb: Long = if (isConnected) 0xFF0A84FF else 0xFF8E8E93
        override val isPersistent: Boolean = false
    }

    data class RingerModeActivity(
        override val id: String = "ringer",
        val mode: RingerState,
        override val timestampMs: Long = System.currentTimeMillis()
    ) : LiveActivity {
        override val priority: Int = 62
        override val accentColorArgb: Long
            get() = when (mode) {
                RingerState.SILENT -> 0xFFFF3B30
                RingerState.VIBRATE -> 0xFFFF9500
                RingerState.NORMAL -> 0xFF34C759
            }
        override val isPersistent: Boolean = false
    }

    data class QuickDockActivity(
        override val id: String = "quick_dock",
        override val timestampMs: Long = System.currentTimeMillis()
    ) : LiveActivity {
        override val priority: Int = 90
        override val accentColorArgb: Long = 0xFF0A84FF
        override val isPersistent: Boolean = false
    }
}

data class IslandUiState(
    val mode: IslandMode = IslandMode.IDLE,
    val primaryActivity: LiveActivity? = null,
    val secondaryActivity: LiveActivity? = null,
    val isScreenOn: Boolean = true,
    val isFullscreenSuppressed: Boolean = false,
    val isOverlayEnabled: Boolean = true,
    val isTorchOn: Boolean = false,
    val ringerState: RingerState = RingerState.NORMAL
) {
    val shouldAnimate: Boolean
        get() = isScreenOn && isOverlayEnabled && !isFullscreenSuppressed && mode != IslandMode.IDLE
}
