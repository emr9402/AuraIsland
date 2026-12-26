package com.auraisland.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraisland.core.model.AnimationSpeed
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.BorderColorMode
import com.auraisland.core.model.BorderGlowMode
import com.auraisland.core.model.IslandThemeStyle
import com.auraisland.overlay.ui.IslandPreviewWidget
import com.auraisland.ui.components.CupertinoDivider
import com.auraisland.ui.components.CupertinoGroupedSection
import com.auraisland.ui.components.CupertinoScaffold
import com.auraisland.ui.components.CupertinoSegmentedControl
import com.auraisland.ui.components.CupertinoSliderRow
import com.auraisland.ui.theme.CupertinoTheme

private val PresetTintColors = listOf(
    0xFF0A84FFL,
    0xFF30D158L,
    0xFFBF5AF2L,
    0xFFFF375FL,
    0xFFFF9F0AL,
    0xFF64D2FFL,
    0xFFFF453AL,
    0xFFFFD60AL,
    0xFFFFFFFFL
)

@Composable
fun AppearanceSettingsScreen(
    settings: AuraSettings,
    isTurkish: Boolean,
    onUpdate: ((AuraSettings) -> AuraSettings) -> Unit,
    onBack: () -> Unit
) {
    val c = CupertinoTheme.colors

    CupertinoScaffold(
        title = if (isTurkish) "Görünüm & Cam" else "Appearance & Glass",
        backLabel = if (isTurkish) "Ayarlar" else "Settings",
        onBack = onBack
    ) {
        IslandPreviewWidget(
            settings = settings,
            isTurkish = isTurkish,
            modifier = Modifier.padding(bottom = 18.dp)
        )

        CupertinoGroupedSection(
            header = if (isTurkish) "Cam ve Tema Stili" else "Glass & Theme Style",
            footer = if (isTurkish) {
                "Buğlu Cam Android 12+ cihazlarda gerçek arka plan bulanıklığı kullanır; Android 9–11 için optimize edilmiş yarı saydam katman uygulanır."
            } else {
                "Frosted Glass uses real blur on Android 12+ and an optimized translucent layer on Android 9–11."
            }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val themes = listOf(
                    Triple(IslandThemeStyle.OLED_BLACK, if (isTurkish) "OLED Siyah" else "OLED Black", Color.Black),
                    Triple(IslandThemeStyle.FROSTED_GLASS, if (isTurkish) "Buğlu Cam" else "Frosted", Color(0xFF3A3A3C)),
                    Triple(IslandThemeStyle.CLEAR_GLASS, if (isTurkish) "Şeffaf Cam" else "Clear Glass", Color(0x55FFFFFF)),
                    Triple(IslandThemeStyle.TINTED_GLASS, if (isTurkish) "Renkli Cam" else "Tinted", Color(settings.tintColorArgb))
                )
                themes.forEach { (style, label, swatch) ->
                    val selected = settings.themeStyle == style
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) c.blue.copy(alpha = 0.14f) else c.secondaryCard.copy(alpha = 0.45f))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) c.blue else c.separator.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onUpdate { it.copy(themeStyle = style) } }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 58.dp, height = 22.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(swatch)
                                .border(0.75.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(11.dp))
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(label, color = c.label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            if (settings.themeStyle == IslandThemeStyle.TINTED_GLASS) {
                CupertinoDivider(startIndentDp = 14)
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = if (isTurkish) "Cam Rengi" else "Glass Tint Color",
                        color = c.label,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ColorSwatchRow(
                        selectedArgb = settings.tintColorArgb,
                        onSelect = { color -> onUpdate { it.copy(tintColorArgb = color) } }
                    )
                }
            }

            if (settings.themeStyle != IslandThemeStyle.OLED_BLACK) {
                CupertinoDivider(startIndentDp = 14)
                CupertinoSliderRow(
                    title = if (isTurkish) "Cam Opaklığı" else "Glass Opacity",
                    value = settings.glassOpacity,
                    valueRange = 0.22f..1.0f,
                    valueLabel = "${(settings.glassOpacity * 100).toInt()}%",
                    onValueChange = { v -> onUpdate { it.copy(glassOpacity = v) } }
                )
            }
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Çevre Çizgisi & Spot Işığı" else "Border Stroke & Spotlight Glow"
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                    if (isTurkish) "Gösterim Modu" else "Display Mode",
                    color = c.secondaryLabel,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                CupertinoSegmentedControl(
                    items = BorderGlowMode.entries,
                    selectedItem = settings.borderGlowMode,
                    labelProvider = {
                        when (it) {
                            BorderGlowMode.ACTIVE_ONLY -> if (isTurkish) "Aktifken" else "Active Only"
                            BorderGlowMode.ALWAYS -> if (isTurkish) "Her Zaman" else "Always"
                            BorderGlowMode.OFF -> if (isTurkish) "Kapalı" else "Off"
                        }
                    },
                    onItemSelected = { mode -> onUpdate { it.copy(borderGlowMode = mode) } }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    if (isTurkish) "Renk Modu" else "Color Mode",
                    color = c.secondaryLabel,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                CupertinoSegmentedControl(
                    items = BorderColorMode.entries,
                    selectedItem = settings.borderColorMode,
                    labelProvider = {
                        when (it) {
                            BorderColorMode.DYNAMIC_APP -> if (isTurkish) "Uygulama" else "Dynamic"
                            BorderColorMode.RGB_SPECTRUM -> "RGB"
                            BorderColorMode.CUSTOM -> if (isTurkish) "Özel" else "Custom"
                        }
                    },
                    onItemSelected = { mode -> onUpdate { it.copy(borderColorMode = mode) } }
                )
            }

            if (settings.borderColorMode == BorderColorMode.CUSTOM) {
                CupertinoDivider(startIndentDp = 14)
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    ColorSwatchRow(
                        selectedArgb = settings.customBorderColorArgb,
                        onSelect = { col -> onUpdate { it.copy(customBorderColorArgb = col) } }
                    )
                }
            }

            CupertinoDivider(startIndentDp = 14)
            CupertinoSliderRow(
                title = if (isTurkish) "Çizgi Kalınlığı" else "Border Width",
                value = settings.borderWidthDp,
                valueRange = 0f..4.0f,
                valueLabel = "%.1f dp".format(settings.borderWidthDp),
                onValueChange = { v -> onUpdate { it.copy(borderWidthDp = v) } }
            )
            CupertinoDivider(startIndentDp = 14)
            CupertinoSliderRow(
                title = if (isTurkish) "Spot Işığı Şiddeti" else "Glow Intensity",
                value = settings.glowIntensity,
                valueRange = 0f..1.0f,
                valueLabel = "${(settings.glowIntensity * 100).toInt()}%",
                onValueChange = { v -> onUpdate { it.copy(glowIntensity = v) } }
            )
            CupertinoDivider(startIndentDp = 14)
            CupertinoSliderRow(
                title = if (isTurkish) "Işık Animasyon Hızı" else "Glow Animation Speed",
                value = settings.borderAnimSpeed,
                valueRange = 0.4f..2.4f,
                valueLabel = "%.1fx".format(settings.borderAnimSpeed),
                onValueChange = { v -> onUpdate { it.copy(borderAnimSpeed = v) } }
            )
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Yay Animasyonu Fiziği (60/120Hz)" else "Spring Animation Physics (60/120Hz)"
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                CupertinoSegmentedControl(
                    items = AnimationSpeed.entries,
                    selectedItem = settings.animationSpeed,
                    labelProvider = {
                        when (it) {
                            AnimationSpeed.SLOW_FLUID -> if (isTurkish) "Yavaş & Akıcı" else "Slow & Fluid"
                            AnimationSpeed.BALANCED -> if (isTurkish) "Dengeli" else "Balanced"
                            AnimationSpeed.FAST -> if (isTurkish) "Hızlı" else "Fast"
                        }
                    },
                    onItemSelected = { speed -> onUpdate { it.copy(animationSpeed = speed) } }
                )
            }
            CupertinoDivider(startIndentDp = 14)
            CupertinoSliderRow(
                title = if (isTurkish) "Yay Esnekliği (Bounciness)" else "Spring Bounciness",
                value = settings.bounciness,
                valueRange = 0f..1.0f,
                valueLabel = "${(settings.bounciness * 100).toInt()}%",
                onValueChange = { v -> onUpdate { it.copy(bounciness = v) } }
            )
        }
    }
}

@Composable
private fun ColorSwatchRow(
    selectedArgb: Long,
    onSelect: (Long) -> Unit
) {
    val c = CupertinoTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PresetTintColors.forEach { argb ->
            val selected = selectedArgb == argb
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(argb))
                    .border(
                        width = if (selected) 3.dp else 1.dp,
                        color = if (selected) c.label else c.separator.copy(alpha = 0.5f),
                        shape = CircleShape
                    )
                    .clickable { onSelect(argb) }
            )
        }
    }
}
