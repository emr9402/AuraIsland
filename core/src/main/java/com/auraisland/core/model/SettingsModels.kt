package com.auraisland.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class IslandThemeStyle {
    OLED_BLACK,
    FROSTED_GLASS,
    CLEAR_GLASS,
    TINTED_GLASS
}

@Serializable
enum class ChargingAnimationStyle {
    FLUID_WAVE,
    NEON_RING,
    SPARKLE_PARTICLES,
    CLASSIC_IOS_BATTERY
}

@Serializable
enum class BorderGlowMode {
    ACTIVE_ONLY,
    ALWAYS,
    OFF
}

@Serializable
enum class BorderColorMode {
    DYNAMIC_APP,
    RGB_SPECTRUM,
    CUSTOM
}

@Serializable
enum class AnimationSpeed(val stiffness: Float, val baseDamping: Float) {
    SLOW_FLUID(stiffness = 190f, baseDamping = 0.86f),
    BALANCED(stiffness = 320f, baseDamping = 0.78f),
    FAST(stiffness = 520f, baseDamping = 0.72f);

    fun dampingRatio(bounciness: Float): Float {
        // bounciness in [0f, 1f]: 0 = overdamped silky, 1 = playful bouncy
        val clamped = bounciness.coerceIn(0f, 1f)
        return (baseDamping + 0.14f - clamped * 0.34f).coerceIn(0.45f, 0.98f)
    }
}

@Serializable
enum class GestureType {
    SINGLE_TAP,
    DOUBLE_TAP,
    LONG_PRESS,
    SWIPE_LEFT,
    SWIPE_RIGHT
}

@Serializable
enum class GestureAction {
    EXPAND_ISLAND,
    OPEN_QUICK_DOCK,
    TOGGLE_FLASHLIGHT,
    OPEN_CAMERA,
    TOGGLE_STOPWATCH,
    TAKE_SCREENSHOT,
    LOCK_SCREEN,
    TOGGLE_RINGER_MODE,
    MEDIA_PLAY_PAUSE,
    LAUNCH_APP,
    DISMISS_ACTIVITY,
    NONE
}

@Serializable
enum class QuickToolType {
    FLASHLIGHT,
    CAMERA,
    STOPWATCH,
    RINGER_MODE,
    CALCULATOR,
    NOTES,
    SCREENSHOT
}

@Serializable
enum class AppLanguage {
    TURKISH,
    ENGLISH,
    SYSTEM
}

@Serializable
data class AuraSettings(
    // Master switches
    val enabled: Boolean = true,
    val useFallbackOverlay: Boolean = false,
    val hideWhenIdle: Boolean = true,
    val hideInFullscreen: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val language: AppLanguage = AppLanguage.TURKISH,

    // Visual theme & glassmorphism
    val themeStyle: IslandThemeStyle = IslandThemeStyle.OLED_BLACK,
    val tintColorArgb: Long = 0xFF0A84FF,
    val glassOpacity: Float = 0.72f,
    val borderGlowMode: BorderGlowMode = BorderGlowMode.ACTIVE_ONLY,
    val borderColorMode: BorderColorMode = BorderColorMode.DYNAMIC_APP,
    val customBorderColorArgb: Long = 0xFF0A84FF,
    val borderWidthDp: Float = 1.5f,
    val glowIntensity: Float = 0.65f,
    val borderAnimSpeed: Float = 1.0f,

    // Spring animation physics
    val animationSpeed: AnimationSpeed = AnimationSpeed.SLOW_FLUID,
    val bounciness: Float = 0.35f,

    // Position & geometry
    val selectedPresetId: String? = null,
    val autoCutoutDetected: Boolean = false,
    val offsetXDp: Float = 0f,
    val offsetYDp: Float = 8f,
    val compactWidthDp: Float = 126f,
    val compactHeightDp: Float = 36f,
    val cornerRadiusDp: Float = 24f,

    // Live activity toggles
    val enableCharging: Boolean = true,
    val chargingAnimationStyle: ChargingAnimationStyle = ChargingAnimationStyle.FLUID_WAVE,
    val enableMedia: Boolean = true,
    val enableNotifications: Boolean = true,
    val showAvatars: Boolean = true,
    val enableBluetooth: Boolean = true,
    val enableRinger: Boolean = true,
    val enableCalls: Boolean = true,
    val enableStopwatchTimer: Boolean = true,

    // Gestures
    val gestures: Map<GestureType, GestureAction> = defaultGestures(),
    val gestureLaunchPackages: Map<GestureType, String> = emptyMap(),

    // Quick Dock
    val quickDockApps: List<String> = emptyList(),
    val quickDockTools: List<QuickToolType> = defaultQuickTools()
) {
    companion object {
        fun defaultGestures(): Map<GestureType, GestureAction> = mapOf(
            GestureType.SINGLE_TAP to GestureAction.EXPAND_ISLAND,
            GestureType.DOUBLE_TAP to GestureAction.MEDIA_PLAY_PAUSE,
            GestureType.LONG_PRESS to GestureAction.OPEN_QUICK_DOCK,
            GestureType.SWIPE_LEFT to GestureAction.DISMISS_ACTIVITY,
            GestureType.SWIPE_RIGHT to GestureAction.TOGGLE_FLASHLIGHT
        )

        fun defaultQuickTools(): List<QuickToolType> = listOf(
            QuickToolType.FLASHLIGHT,
            QuickToolType.CAMERA,
            QuickToolType.STOPWATCH,
            QuickToolType.RINGER_MODE,
            QuickToolType.CALCULATOR,
            QuickToolType.NOTES
        )
    }
}
