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

enum class BluetoothDeviceCategory {
    TWS_EARBUDS,
    OVER_EAR_HEADPHONES,
    CAR_AUDIO,
    SPEAKER,
    GENERIC
}

enum class HeadphoneBrand(val displayName: String) {
    ANKER_SOUNDCORE("Soundcore"),
    UGREEN("Ugreen"),
    HUAWEI_FREEBUDS("Huawei FreeBuds"),
    SAMSUNG_BUDS("Galaxy Buds"),
    APPLE_AIRPODS("AirPods"),
    SONY("Sony"),
    JBL("JBL"),
    XIAOMI_REDMI("Xiaomi / Redmi Buds"),
    QCY("QCY"),
    BASEUS("Baseus"),
    NOTHING_EAR("Nothing Ear"),
    MARSHALL("Marshall"),
    GENERIC("Bluetooth")
}

enum class NavDirection {
    STRAIGHT,
    LEFT,
    RIGHT,
    UTURN,
    ARRIVED
}

enum class FaceIdStatus {
    SCANNING,
    UNLOCKED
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
        val voltageMv: Int? = null,
        val temperatureTenthsC: Int? = null,
        val currentMa: Int? = null,
        val estimatedChargeTimeMinutes: Int? = null,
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
        val appName: String = "Telefon",
        val packageName: String? = null,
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
        val brand: HeadphoneBrand = HeadphoneBrand.GENERIC,
        val category: BluetoothDeviceCategory = BluetoothDeviceCategory.TWS_EARBUDS,
        val leftBattery: Int? = null,
        val rightBattery: Int? = null,
        val caseBattery: Int? = null,
        override val timestampMs: Long = System.currentTimeMillis()
    ) : LiveActivity {
        override val priority: Int = 60
        override val accentColorArgb: Long
            get() = when {
                !isConnected -> 0xFF8E8E93
                category == BluetoothDeviceCategory.CAR_AUDIO -> 0xFF30D158
                brand == HeadphoneBrand.ANKER_SOUNDCORE -> 0xFF00B4FF
                brand == HeadphoneBrand.SAMSUNG_BUDS -> 0xFF4D8BFF
                brand == HeadphoneBrand.HUAWEI_FREEBUDS -> 0xFFFF4B5C
                brand == HeadphoneBrand.SONY -> 0xFFD4AF37
                brand == HeadphoneBrand.JBL -> 0xFFFF6D00
                brand == HeadphoneBrand.MARSHALL -> 0xFFCFA86B
                else -> 0xFF0A84FF
            }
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

    data class FlashlightActivity(
        override val id: String = "flashlight",
        val isOn: Boolean,
        val level: Int = if (isOn) 3 else 0, // 0 = off, 1..5 = 20%..100%
        val supportsVariableStrength: Boolean = true,
        override val timestampMs: Long = System.currentTimeMillis()
    ) : LiveActivity {
        val brightnessPercent: Int get() = if (!isOn) 0 else (level.coerceIn(1, 5) * 20)
        override val priority: Int = 58
        override val accentColorArgb: Long = if (isOn) 0xFFFFD60A else 0xFF8E8E93
        override val isPersistent: Boolean = isOn
    }

    data class RecordingActivity(
        override val id: String = "recording",
        val label: String = "Ekran kaydı",
        val startedAtElapsedMs: Long,
        val accumulatedMs: Long = 0L,
        val isRecording: Boolean = true,
        val isPaused: Boolean = false,
        override val timestampMs: Long = System.currentTimeMillis()
    ) : LiveActivity {
        override val priority: Int = 72
        override val accentColorArgb: Long = 0xFFFF3B30
        override val isPersistent: Boolean = isRecording
    }

    data class LiveScoreActivity(
        override val id: String = "live_score",
        val homeTeam: String,
        val awayTeam: String,
        val homeScore: Int,
        val awayScore: Int,
        val minuteText: String,
        val league: String = "Süper Lig",
        override val timestampMs: Long = System.currentTimeMillis()
    ) : LiveActivity {
        override val priority: Int = 48
        override val accentColorArgb: Long = 0xFF30D158
        override val isPersistent: Boolean = true
    }

    data class NavigationActivity(
        override val id: String = "navigation",
        val roadName: String = "Atatürk Caddesi",
        val maneuverText: String = "Sağa dön",
        val distanceText: String,
        val etaText: String,
        val remainingDistanceText: String = "4,2 km",
        val arrivalTimeText: String = "23:58",
        val direction: NavDirection = NavDirection.RIGHT,
        override val timestampMs: Long = System.currentTimeMillis()
    ) : LiveActivity {
        override val priority: Int = 68
        override val accentColorArgb: Long = 0xFF0A84FF
        override val isPersistent: Boolean = true
    }

    data class FaceIdActivity(
        override val id: String = "face_id",
        val status: FaceIdStatus = FaceIdStatus.SCANNING,
        override val timestampMs: Long = System.currentTimeMillis()
    ) : LiveActivity {
        override val priority: Int = 95
        override val accentColorArgb: Long = if (status == FaceIdStatus.UNLOCKED) 0xFF30D158 else 0xFF64D2FF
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
    val activeActivities: List<LiveActivity> = emptyList(),
    val isScreenOn: Boolean = true,
    val isFullscreenSuppressed: Boolean = false,
    val isShadeSuppressed: Boolean = false,
    val isSystemChipSuppressed: Boolean = false,
    val isLocked: Boolean = false,
    val isInlineReplyFocused: Boolean = false,
    val reduceMotion: Boolean = false,
    val idlePulseNonce: Long = 0L,
    val isOverlayEnabled: Boolean = true,
    val isTorchOn: Boolean = false,
    val torchLevel: Int = 0,
    val ringerState: RingerState = RingerState.NORMAL
) {
    val isSuppressed: Boolean
        get() = !isScreenOn || !isOverlayEnabled || isFullscreenSuppressed || isShadeSuppressed || isSystemChipSuppressed

    val shouldAnimate: Boolean
        get() = !isSuppressed && !reduceMotion && mode != IslandMode.IDLE
}
