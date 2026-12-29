package com.auraisland.core.battery

import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.BorderGlowMode
import com.auraisland.core.model.CardThemeStyle
import com.auraisland.core.model.IdleDisplayMode
import com.auraisland.core.model.IslandThemeStyle
import com.auraisland.core.model.PillThemeStyle

enum class BatteryRating {
    EXCELLENT,
    GOOD,
    HIGH_DRAIN
}

data class BatteryTip(
    val titleTr: String,
    val titleEn: String,
    val impactPoints: Int,
    val isOptimal: Boolean
)

data class BatteryAssessment(
    val score: Int,
    val rating: BatteryRating,
    val tips: List<BatteryTip>
)

/**
 * Evaluates live battery impact of active AuraIsland visual settings and offers a 1-tap OLED Eco preset.
 */
object BatteryAdvisor {

    fun evaluate(settings: AuraSettings): BatteryAssessment {
        var score = 100
        val tips = mutableListOf<BatteryTip>()

        if (settings.pillTheme.isAnimated) {
            score -= 22
            tips += BatteryTip(
                titleTr = "Animatif hap teması aktif (${settings.pillTheme.name})",
                titleEn = "Animated pill theme active (${settings.pillTheme.name})",
                impactPoints = -22,
                isOptimal = false
            )
        } else {
            tips += BatteryTip(
                titleTr = "Sabit hap teması (düşük GPU tüketimi)",
                titleEn = "Static pill theme (low GPU usage)",
                impactPoints = 0,
                isOptimal = true
            )
        }

        if (settings.blurEnabled) {
            score -= 16
            tips += BatteryTip(
                titleTr = "Cam blur efekti açık",
                titleEn = "Glass blur effect enabled",
                impactPoints = -16,
                isOptimal = false
            )
        } else {
            tips += BatteryTip(
                titleTr = "Cam blur kapalı (pil tasarrufu)",
                titleEn = "Glass blur disabled (battery saver)",
                impactPoints = 0,
                isOptimal = true
            )
        }

        if (settings.borderGlowMode == BorderGlowMode.ALWAYS) {
            score -= 12
            tips += BatteryTip(
                titleTr = "Kenar ışığı her zaman açık",
                titleEn = "Border glow set to always on",
                impactPoints = -12,
                isOptimal = false
            )
        } else {
            tips += BatteryTip(
                titleTr = "Kenar ışığı yalnızca aktifken çalışır",
                titleEn = "Border glow runs only when active",
                impactPoints = 0,
                isOptimal = true
            )
        }

        if (settings.idleDisplayMode == IdleDisplayMode.PILL) {
            score -= 10
            tips += BatteryTip(
                titleTr = "Boşta hap her zaman çiziliyor",
                titleEn = "Idle pill always rendered",
                impactPoints = -10,
                isOptimal = false
            )
        } else {
            tips += BatteryTip(
                titleTr = "Boşta mod gizli/kapalı (sıfır çizim)",
                titleEn = "Idle mode hidden/off (zero draw)",
                impactPoints = 0,
                isOptimal = true
            )
        }

        if (settings.cardTheme != CardThemeStyle.PURE_BLACK &&
            !(settings.cardTheme == CardThemeStyle.MATCH_PILL && settings.pillTheme == PillThemeStyle.BLACK)
        ) {
            score -= 8
            tips += BatteryTip(
                titleTr = "Açık kartlarda OLED siyah dışı tema kullanılıyor",
                titleEn = "Non-OLED black theme used on expanded cards",
                impactPoints = -8,
                isOptimal = false
            )
        } else {
            tips += BatteryTip(
                titleTr = "Saf OLED siyah kartlar (piksel kapalı)",
                titleEn = "Pure OLED black cards (pixels off)",
                impactPoints = 0,
                isOptimal = true
            )
        }

        if (settings.showOnLockScreen) {
            score -= 5
            tips += BatteryTip(
                titleTr = "Kilit ekranında gösterim açık",
                titleEn = "Show on lock screen enabled",
                impactPoints = -5,
                isOptimal = false
            )
        }

        val clamped = score.coerceIn(0, 100)
        val rating = when {
            clamped >= 80 -> BatteryRating.EXCELLENT
            clamped >= 55 -> BatteryRating.GOOD
            else -> BatteryRating.HIGH_DRAIN
        }

        return BatteryAssessment(score = clamped, rating = rating, tips = tips)
    }

    fun applyOledEcoPreset(settings: AuraSettings): AuraSettings {
        return settings.copy(
            pillTheme = PillThemeStyle.BLACK,
            cardTheme = CardThemeStyle.PURE_BLACK,
            themeStyle = IslandThemeStyle.OLED_BLACK,
            blurEnabled = false,
            borderGlowMode = BorderGlowMode.ACTIVE_ONLY,
            idleDisplayMode = IdleDisplayMode.HIDDEN,
            hideWhenIdle = true
        )
    }
}
