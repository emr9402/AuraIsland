package com.auraisland.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class AnchorMode {
    AUTO,
    CENTER,
    LEFT_EDGE,
    RIGHT_EDGE
}

@Serializable
enum class IdleDisplayMode {
    PILL,
    HIDDEN,
    OFF
}

@Serializable
enum class PillThemeStyle(val isAnimated: Boolean) {
    // Animatif temalar
    FLUID_GLASS(true),
    AURORA(true),
    PULSE(true),
    COMET(true),
    PRISM(true),
    SPARK(true),
    // Sade & klasik temalar
    BLACK(false),
    GLASS_EDGE(false),
    THIN_LINE(false),
    MODULE_COLOR(false),
    NEON(false),
    GRAPHITE(false),
    NIGHT(false)
}

@Serializable
enum class CardThemeStyle {
    MATCH_PILL,
    PURE_BLACK,
    MODULE_COLOR,
    OBSIDIAN,
    DARK_TRANSLUCENT,
    CRYSTAL_GLASS,
    DEONIT_DESIGN,
    CUSTOM_STUDIO
}

@Serializable
data class CustomDesignConfig(
    val baseColorArgb: Long = 0xFF141824,
    val opacity: Float = 0.84f,
    val albumGlowEnabled: Boolean = true,
    val glassRimGlowEnabled: Boolean = true,
    val topHighlightLine: Boolean = true
)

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
enum class SpringFlexibility(val dampingDelta: Float) {
    SIMPLE(0.16f),
    NORMAL(0.0f),
    ELASTIC(-0.18f)
}

@Serializable
enum class AnimationSpeed(val stiffness: Float, val baseDamping: Float) {
    SLOW_FLUID(stiffness = 185f, baseDamping = 0.82f),
    BALANCED(stiffness = 320f, baseDamping = 0.76f),
    FAST(stiffness = 520f, baseDamping = 0.70f);

    fun dampingRatio(bounciness: Float): Float {
        val clamped = bounciness.coerceIn(0f, 1f)
        return (baseDamping + 0.14f - clamped * 0.34f).coerceIn(0.45f, 0.98f)
    }

    fun dampingRatio(flexibility: SpringFlexibility): Float {
        return (baseDamping + flexibility.dampingDelta).coerceIn(0.42f, 0.98f)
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
enum class CutoutPlacementMode {
    BELOW_CUTOUT, // Çentiğin Altında (Önerilen / Varsayılan)
    OVER_CUTOUT   // Çentik Üzerinde
}

@Serializable
enum class ExpansionLayoutStyle {
    DROPLET,   // Damla (default)
    SATELLITE, // Uydu
    SPLIT,     // Split
    CLASSIC    // Klasik
}

@Serializable
enum class FaceIdDisplayStyle {
    PILL,       // Hap: lock left + green scan ring right (never covers lock clock)
    LARGE_CARD  // Büyük kart: 3D green wireframe globe -> smiling Face ID
}

@Serializable
enum class ExpandedCardWidthPreset {
    NARROW,     // Dar (272 dp)
    NORMAL,     // Normal (296 dp) — default
    FULL_WIDTH  // Tam Geniş (Ekran - 24 dp)
}

@Serializable
enum class UiScaleOption(val factor: Float) {
    SMALL(0.88f),  // Küçük
    NORMAL(1.00f), // Normal
    LARGE(1.14f)   // Büyük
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
    val idleDisplayMode: IdleDisplayMode = IdleDisplayMode.PILL,
    val hideInFullscreen: Boolean = true,
    val hideWhenNotificationShadeOpen: Boolean = true,
    val hideOnSystemLiveChip: Boolean = true,
    val showOnLockScreen: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val language: AppLanguage = AppLanguage.TURKISH,

    // Visual theme & v2.0 Studio
    val themeStyle: IslandThemeStyle = IslandThemeStyle.OLED_BLACK,
    val pillTheme: PillThemeStyle = PillThemeStyle.FLUID_GLASS,
    val cardTheme: CardThemeStyle = CardThemeStyle.MATCH_PILL,
    val deonitOpacity: Float = 0.80f,
    val customDesign: CustomDesignConfig = CustomDesignConfig(),
    val tintColorArgb: Long = 0xFF0A84FF,
    val glassOpacity: Float = 0.72f,
    val blurEnabled: Boolean = true,
    val borderGlowMode: BorderGlowMode = BorderGlowMode.ACTIVE_ONLY,
    val borderColorMode: BorderColorMode = BorderColorMode.DYNAMIC_APP,
    val customBorderColorArgb: Long = 0xFF0A84FF,
    val borderWidthDp: Float = 1.5f,
    val glowIntensity: Float = 0.65f,
    val borderAnimSpeed: Float = 1.0f,

    // Spring animation physics & behavior
    val expansionLayoutStyle: ExpansionLayoutStyle = ExpansionLayoutStyle.DROPLET,
    val autoPreviewOnLayoutChange: Boolean = true,
    val animationSpeed: AnimationSpeed = AnimationSpeed.SLOW_FLUID,
    val springFlexibility: SpringFlexibility = SpringFlexibility.NORMAL,
    val bounciness: Float = 0.35f,
    val autoCollapseSeconds: Int = 6,
    val hapticsEnabled: Boolean = true,
    val vibrateOnLongPress: Boolean = true,
    val idleTouchReact: Boolean = true,
    val enableInlineQuickReply: Boolean = false,

    // Position, Anchor & Geometry
    val selectedPresetId: String? = null,
    val autoCutoutDetected: Boolean = false,
    val cutoutPlacementMode: CutoutPlacementMode = CutoutPlacementMode.BELOW_CUTOUT,
    val showAlignmentGuide: Boolean = false,
    val alignToCameraHole: Boolean = true,
    val anchorMode: AnchorMode = AnchorMode.AUTO,
    val detectedAnchor: AnchorMode = AnchorMode.CENTER,
    val cutoutEdgeMarginDp: Float = 12f,
    val cutoutWidthDp: Float = 38f,
    val cutoutLeftDp: Float = 0f,
    val cutoutRightDp: Float = 0f,
    val cutoutTopDp: Float = 0f,
    val cutoutBottomDp: Float = 36f,
    val offsetXDp: Float = 0f,
    val offsetYDp: Float = 0f,
    val compactWidthDp: Float = 96f,
    val maxCompactWidthDp: Float = 144f,
    val compactHeightDp: Float = 36f,
    val cornerRadiusDp: Float = 24f,
    val wideExpandedCard: Boolean = false,
    val expandedCardWidthPreset: ExpandedCardWidthPreset = ExpandedCardWidthPreset.NORMAL,
    val expandedCardWidthDp: Float = 296f,
    val expandedCardScale: UiScaleOption = UiScaleOption.NORMAL,
    val cardFontScale: UiScaleOption = UiScaleOption.NORMAL,

    // Live activity toggles (11 individual modules)
    val enableAllModules: Boolean = true,
    val enableDock: Boolean = true,
    val enableFlashlightModule: Boolean = true,
    val enableFaceId: Boolean = true,
    val faceIdDisplayStyle: FaceIdDisplayStyle = FaceIdDisplayStyle.LARGE_CARD,
    val enableCharging: Boolean = true,
    val chargingAutoHideSeconds: Int = 0,
    val showChargingDetails: Boolean = true,
    val chargingAnimationStyle: ChargingAnimationStyle = ChargingAnimationStyle.FLUID_WAVE,
    val enableMedia: Boolean = true,
    val keepMediaWhenPaused: Boolean = true,
    val squigglySeekbar: Boolean = true,
    val enableNotifications: Boolean = true,
    val showSystemNotifications: Boolean = false,
    val showAvatars: Boolean = true,
    val autoExpandOnMessage: Boolean = false,
    val suppressSystemHeadsUp: Boolean = false,
    val excludedNotificationPackages: Set<String> = emptySet(),
    val enableBluetooth: Boolean = true,
    val enableRinger: Boolean = true,
    val enableCalls: Boolean = true,
    val enableStopwatchTimer: Boolean = true,
    val enableRecording: Boolean = true,
    val enableNavigation: Boolean = true,

    // Gestures
    val gestures: Map<GestureType, GestureAction> = defaultGestures(),
    val gestureLaunchPackages: Map<GestureType, String> = emptyMap(),
    val idleDoubleTapAction: GestureAction = GestureAction.OPEN_QUICK_DOCK,
    val idleLongPressAction: GestureAction = GestureAction.TOGGLE_FLASHLIGHT,

    // Quick Dock
    val quickDockApps: List<String> = emptyList(),
    val quickDockTools: List<QuickToolType> = defaultQuickTools()
) {
    fun resolvedAnchor(): AnchorMode = if (anchorMode == AnchorMode.AUTO) detectedAnchor else anchorMode

    fun activeModulesCount(): Int = listOf(
        enableMedia,
        enableCharging,
        enableFlashlightModule,
        enableFaceId,
        enableNotifications,
        enableDock,
        enableBluetooth,
        enableCalls,
        enableStopwatchTimer,
        enableRecording,
        enableNavigation
    ).count { it }

    companion object {
        const val TOTAL_MODULES_COUNT = 11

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
