package com.auraisland.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallSplit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.BorderGlowMode
import com.auraisland.core.model.CardThemeStyle
import com.auraisland.core.model.ExpansionLayoutStyle
import com.auraisland.core.model.PillThemeStyle
import com.auraisland.ui.components.CupertinoCheckmarkRow
import com.auraisland.ui.components.CupertinoDivider
import com.auraisland.ui.components.CupertinoGroupedSection
import com.auraisland.ui.components.CupertinoScaffold
import com.auraisland.ui.components.CupertinoSearchCircleButton
import com.auraisland.ui.components.CupertinoSettingRow
import com.auraisland.ui.components.CupertinoSliderRow
import com.auraisland.ui.components.CupertinoSwitchRow
import com.auraisland.ui.components.ExpandedCardSizeControlsSection
import com.auraisland.ui.theme.CupertinoTheme

@Composable
fun AppearanceTabScreen(
    settings: AuraSettings,
    isTurkish: Boolean,
    onOpenSearch: () -> Unit,
    onOpenStudio: () -> Unit,
    onPreviewLayout: () -> Unit = {},
    onUpdate: ((AuraSettings) -> AuraSettings) -> Unit
) {
    val c = CupertinoTheme.colors

    CupertinoScaffold(
        title = if (isTurkish) "Görünüm" else "Appearance",
        subtitle = if (isTurkish) "Düzen, kart boyutu, animatif temalar & stüdyo" else "Layouts, card sizing, themes & studio",
        trailingAction = { CupertinoSearchCircleButton(onClick = onOpenSearch) }
    ) {
        ExpandedCardSizeControlsSection(
            settings = settings,
            isTurkish = isTurkish,
            onUpdate = onUpdate
        )

        CupertinoGroupedSection(
            header = if (isTurkish) "Düzen & Açılma Animasyonu" else "Layout & Expansion",
            footer = if (isTurkish) {
                "Düzen seçtiğinizde Otomatik Önizleme açıksa ada yeni animasyonu canlı gösterir."
            } else {
                "With Auto Preview on, selecting a layout opens the island live to demonstrate the animation."
            }
        ) {
            val layouts = listOf(
                Triple(
                    ExpansionLayoutStyle.DROPLET,
                    if (isTurkish) "Damla" else "Droplet",
                    if (isTurkish) "Parlak kenarlı sıvı damla süzülür" else "Bright-rimmed liquid orb detaches"
                ) to (Icons.Rounded.WaterDrop to c.blue),
                Triple(
                    ExpansionLayoutStyle.SATELLITE,
                    if (isTurkish) "Uydu" else "Satellite",
                    if (isTurkish) "Yan baloncukla ayrık kart açılır" else "Side bubble + detached card"
                ) to (Icons.Rounded.BubbleChart to c.teal),
                Triple(
                    ExpansionLayoutStyle.SPLIT,
                    "Split",
                    if (isTurkish) "Yan yaylarla ayrık kart geçişi" else "Side-spring detached transition"
                ) to (Icons.AutoMirrored.Rounded.CallSplit to c.indigo),
                Triple(
                    ExpansionLayoutStyle.CLASSIC,
                    if (isTurkish) "Klasik" else "Classic",
                    if (isTurkish) "Tek hap doğrudan büyür" else "Single pill expands in place"
                ) to (Icons.Rounded.CropSquare to c.gray)
            )
            layouts.forEachIndexed { idx, (info, visual) ->
                if (idx > 0) CupertinoDivider()
                val (style, title, desc) = info
                val (icon, iconBg) = visual
                CupertinoCheckmarkRow(
                    title = title,
                    subtitle = desc,
                    selected = settings.expansionLayoutStyle == style,
                    icon = icon,
                    iconColor = iconBg,
                    onClick = {
                        onUpdate { it.copy(expansionLayoutStyle = style) }
                        if (settings.autoPreviewOnLayoutChange) onPreviewLayout()
                    }
                )
            }
            CupertinoDivider(startIndentDp = 16)
            CupertinoSwitchRow(
                title = if (isTurkish) "Otomatik Önizleme" else "Auto Preview on Select",
                subtitle = if (isTurkish) "Düzen seçildiğinde adayı canlı açıp göster" else "Automatically open the island to preview layout",
                checked = settings.autoPreviewOnLayoutChange,
                onCheckedChange = { on -> onUpdate { it.copy(autoPreviewOnLayoutChange = on) } }
            )
            CupertinoDivider(startIndentDp = 16)
            CupertinoSwitchRow(
                title = if (isTurkish) "Cam Blur / Şeffaflık Efekti" else "Glass Translucency Effect",
                subtitle = if (isTurkish) "Kapalıyken daha koyu OLED tonu ve düşük pil tüketimi" else "Higher contrast OLED look & lower battery draw",
                checked = settings.blurEnabled,
                onCheckedChange = { on -> onUpdate { it.copy(blurEnabled = on) } }
            )
        }

        CupertinoGroupedSection(header = if (isTurkish) "Canlı Tasarım Stüdyosu" else "Live Design Studio") {
            CupertinoSettingRow(
                title = if (isTurkish) "Kendi Tasarımını Yap" else "Custom Design Studio",
                subtitle = if (isTurkish) "Taban rengi, opaklık, yükselen albüm ışıması & cam kenar parlaklığı" else "Base color, opacity, rising album glow & glass rim",
                icon = Icons.Rounded.AutoAwesome,
                iconColor = c.purple,
                onClick = onOpenStudio
            )
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Animatif Temalar (Hap & Kenar Işığı)" else "Animated Pill Themes",
            footer = if (isTurkish) {
                "Sistemde 'Hareketi azalt' açıksa animasyonlar otomatik olarak sabit kalır. Kamera deliği üstü her temada OLED siyahıdır."
            } else {
                "Stays static when system Reduce Motion is enabled. Cutout area always remains OLED black."
            }
        ) {
            val animated = listOf(
                Triple(PillThemeStyle.FLUID_GLASS, "Fluid Glass", listOf(Color(0xFF64D2FF), Color(0xFFBF5AF2), Color(0xFFFF375F))),
                Triple(PillThemeStyle.AURORA, "Aurora", listOf(Color(0xFF00F5A0), Color(0xFF00D9F5), Color(0xFF8A2BE2))),
                Triple(PillThemeStyle.PULSE, if (isTurkish) "Nabız" else "Pulse", listOf(c.blue, c.blue.copy(alpha = 0.35f))),
                Triple(PillThemeStyle.COMET, if (isTurkish) "Kuyruklu yıldız" else "Comet", listOf(Color(0xFF2C2C2E), Color.White)),
                Triple(PillThemeStyle.PRISM, if (isTurkish) "Prizma" else "Prism", listOf(Color(0xFFFFC1CC), Color(0xFFB5EAD7), Color(0xFFC7CEEA))),
                Triple(PillThemeStyle.SPARK, if (isTurkish) "Kıvılcım" else "Spark", listOf(Color(0xFFFFB703), Color(0xFFFB8500)))
            )
            animated.forEachIndexed { idx, (style, label, colors) ->
                if (idx > 0) CupertinoDivider()
                CupertinoCheckmarkRow(
                    title = label,
                    selected = settings.pillTheme == style,
                    leadingBadge = { ThemeSwatchBadge(colors) },
                    onClick = { onUpdate { it.copy(pillTheme = style, borderGlowMode = BorderGlowMode.ALWAYS) } }
                )
            }
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Sade & Klasik Temalar" else "Classic & Minimal Themes"
        ) {
            val classics = listOf(
                Triple(PillThemeStyle.BLACK, if (isTurkish) "Siyah" else "OLED Black", listOf(Color.Black, Color(0xFF2C2C2E))),
                Triple(PillThemeStyle.GLASS_EDGE, if (isTurkish) "Cam kenar" else "Glass Edge", listOf(Color(0xFF3A3A3C), Color(0xAAFFFFFF))),
                Triple(PillThemeStyle.THIN_LINE, if (isTurkish) "İnce çizgi" else "Thin Line", listOf(Color(0xFF1C1C1E), Color(0xFF636366))),
                Triple(PillThemeStyle.MODULE_COLOR, if (isTurkish) "Modül rengi" else "Module Color", listOf(c.green, Color(0xFF0B2E17))),
                Triple(PillThemeStyle.NEON, "Neon", listOf(c.teal, c.blue)),
                Triple(PillThemeStyle.GRAPHITE, if (isTurkish) "Grafit" else "Graphite", listOf(Color(0xFF3C4048), Color(0xFF1C1E22))),
                Triple(PillThemeStyle.NIGHT, if (isTurkish) "Gece" else "Night", listOf(Color(0xFF1A2542), Color(0xFF090D18)))
            )
            classics.forEachIndexed { idx, (style, label, colors) ->
                if (idx > 0) CupertinoDivider()
                CupertinoCheckmarkRow(
                    title = label,
                    selected = settings.pillTheme == style,
                    leadingBadge = { ThemeSwatchBadge(colors) },
                    onClick = { onUpdate { it.copy(pillTheme = style) } }
                )
            }
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Kart İçi Teması (Haptan Bağımsız)" else "Expanded Card Theme"
        ) {
            val cards = listOf(
                CardThemeStyle.MATCH_PILL to (if (isTurkish) "Temaya uygun" else "Match Pill"),
                CardThemeStyle.PURE_BLACK to (if (isTurkish) "Saf siyah" else "Pure Black"),
                CardThemeStyle.MODULE_COLOR to (if (isTurkish) "Modül rengi" else "Module Color"),
                CardThemeStyle.OBSIDIAN to (if (isTurkish) "Siyah Obsidyen" else "Black Obsidian"),
                CardThemeStyle.DARK_TRANSLUCENT to (if (isTurkish) "Koyu Saydam Cam" else "Dark Translucent"),
                CardThemeStyle.CRYSTAL_GLASS to (if (isTurkish) "Kristal Cam (Buzlu)" else "Crystal Glass"),
                CardThemeStyle.DEONIT_DESIGN to "Deonit Design",
                CardThemeStyle.CUSTOM_STUDIO to (if (isTurkish) "Özel Tasarım" else "Custom Studio")
            )
            cards.forEachIndexed { idx, (style, label) ->
                if (idx > 0) CupertinoDivider(startIndentDp = 16)
                CupertinoCheckmarkRow(
                    title = label,
                    selected = settings.cardTheme == style,
                    onClick = {
                        if (style == CardThemeStyle.CUSTOM_STUDIO) {
                            onUpdate { it.copy(cardTheme = style) }
                            onOpenStudio()
                        } else {
                            onUpdate { it.copy(cardTheme = style) }
                        }
                    }
                )
            }
            if (settings.cardTheme == CardThemeStyle.DEONIT_DESIGN) {
                CupertinoDivider(startIndentDp = 16)
                CupertinoSliderRow(
                    title = if (isTurkish) "Deonit Opaklık" else "Deonit Opacity",
                    value = settings.deonitOpacity,
                    valueRange = 0.30f..1.0f,
                    valueLabel = "${(settings.deonitOpacity * 100).toInt()}%",
                    onValueChange = { v -> onUpdate { it.copy(deonitOpacity = v) } }
                )
            }
        }

        CupertinoGroupedSection(header = if (isTurkish) "Işık & Kenarlık Ayarları" else "Glow & Border Tuning") {
            CupertinoSliderRow(
                title = if (isTurkish) "Çizgi Kalınlığı" else "Border Width",
                value = settings.borderWidthDp,
                valueRange = 0f..4f,
                valueLabel = "%.1f dp".format(settings.borderWidthDp),
                onValueChange = { v -> onUpdate { it.copy(borderWidthDp = v) } }
            )
            CupertinoDivider(startIndentDp = 16)
            CupertinoSliderRow(
                title = if (isTurkish) "Parlama Şiddeti" else "Glow Intensity",
                value = settings.glowIntensity,
                valueRange = 0f..1f,
                valueLabel = "${(settings.glowIntensity * 100).toInt()}%",
                onValueChange = { v -> onUpdate { it.copy(glowIntensity = v) } }
            )
            CupertinoDivider(startIndentDp = 16)
            CupertinoSliderRow(
                title = if (isTurkish) "Işık Hızı" else "Animation Speed",
                value = settings.borderAnimSpeed,
                valueRange = 0.4f..2.4f,
                valueLabel = "%.1fx".format(settings.borderAnimSpeed),
                onValueChange = { v -> onUpdate { it.copy(borderAnimSpeed = v) } }
            )
        }
    }
}

@Composable
private fun ThemeSwatchBadge(colors: List<Color>) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(Color.Black)
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(colors),
                shape = RoundedCornerShape(7.dp)
            )
    )
}
