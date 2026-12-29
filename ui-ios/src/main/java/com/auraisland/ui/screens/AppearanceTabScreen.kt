package com.auraisland.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.BorderGlowMode
import com.auraisland.core.model.CardThemeStyle
import com.auraisland.core.model.ExpansionLayoutStyle
import com.auraisland.core.model.PillThemeStyle
import com.auraisland.overlay.ui.IslandPreviewWidget
import com.auraisland.ui.components.CupertinoDivider
import com.auraisland.ui.components.CupertinoGroupedSection
import com.auraisland.ui.components.CupertinoScaffold
import com.auraisland.ui.components.CupertinoSegmentedControl
import com.auraisland.ui.components.CupertinoSettingRow
import com.auraisland.ui.components.CupertinoSliderRow
import com.auraisland.ui.components.CupertinoSwitchRow
import com.auraisland.ui.theme.CupertinoTheme

@Composable
fun AppearanceTabScreen(
    settings: AuraSettings,
    isTurkish: Boolean,
    onOpenSearch: () -> Unit,
    onOpenStudio: () -> Unit,
    onUpdate: ((AuraSettings) -> AuraSettings) -> Unit
) {
    val c = CupertinoTheme.colors

    CupertinoScaffold(
        title = if (isTurkish) "Görünüm" else "Appearance",
        subtitle = if (isTurkish) "Damla düzeni, animatif hap temaları & stüdyo" else "Droplet layout, animated themes & studio",
        trailingAction = {
            IconButton(onClick = onOpenSearch) {
                Icon(Icons.Rounded.Search, contentDescription = "Search", tint = c.blue)
            }
        }
    ) {
        IslandPreviewWidget(
            settings = settings,
            isTurkish = isTurkish,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Düzen > Damla (Liquid Droplet) & Cam Blur toggle
        CupertinoGroupedSection(
            header = if (isTurkish) "Düzen & Açılma Animasyonu" else "Layout & Expansion",
            footer = if (isTurkish) {
                "Damla: Hapın alt merkezinden yuvarlak sıvı damla ayrılıp aşağı süzülerek geniş karta dönüşür; kapanırken ters yönde hapın içine çekilir."
            } else {
                "Droplet: A liquid drop detaches from the bottom-center of the pill, falls and morphs into the expanded card."
            }
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                CupertinoSegmentedControl(
                    items = ExpansionLayoutStyle.entries,
                    selectedItem = settings.expansionLayoutStyle,
                    labelProvider = {
                        when (it) {
                            ExpansionLayoutStyle.DROPLET -> if (isTurkish) "Damla" else "Droplet"
                            ExpansionLayoutStyle.STANDARD -> if (isTurkish) "Standart" else "Standard"
                        }
                    },
                    onItemSelected = { style -> onUpdate { it.copy(expansionLayoutStyle = style) } }
                )
            }
            CupertinoDivider(startIndentDp = 16)
            CupertinoSwitchRow(
                title = if (isTurkish) "Cam Blur / Şeffaflık Efekti" else "Glass Translucency Effect",
                subtitle = if (isTurkish) "Kapalıyken daha koyu OLED tonu ve düşük pil tüketimi" else "Higher contrast OLED look & lower battery draw when off",
                checked = settings.blurEnabled,
                onCheckedChange = { on -> onUpdate { it.copy(blurEnabled = on) } }
            )
        }

        // Kendi Tasarımını Yap entry
        CupertinoGroupedSection(header = if (isTurkish) "Canlı Tasarım Stüdyosu" else "Live Design Studio") {
            CupertinoSettingRow(
                title = if (isTurkish) "Kendi Tasarımını Yap" else "Custom Design Studio",
                subtitle = if (isTurkish) "Taban rengi, opaklık, yükselen albüm ışıması & cam kenar parlaklığı" else "Base color, opacity, rising album glow & glass rim",
                icon = Icons.Rounded.AutoAwesome,
                iconColor = c.purple,
                onClick = onOpenStudio
            )
        }

        // Animated Pill Themes (6)
        CupertinoGroupedSection(
            header = if (isTurkish) "Animatif Temalar (Hap & Kenar Işığı)" else "Animated Pill Themes",
            footer = if (isTurkish) {
                "Sistemde 'Hareketi azalt' açıksa animasyonlar otomatik olarak sabit kalır. Kamera deliği üstü her temada OLED siyahıdır."
            } else {
                "Automatically stays static when system Reduce Motion is enabled. Cutout area always stays OLED black."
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
            ThemeChipGrid(
                items = animated,
                selectedStyle = settings.pillTheme,
                onSelect = { style -> onUpdate { it.copy(pillTheme = style, borderGlowMode = BorderGlowMode.ALWAYS) } }
            )
        }

        // Classic / Minimal Pill Themes (7)
        CupertinoGroupedSection(
            header = if (isTurkish) "Sade & Klasik Temalar" else "Classic & Minimal Themes"
        ) {
            val classics = listOf(
                Triple(PillThemeStyle.BLACK, if (isTurkish) "Siyah" else "OLED Black", listOf(Color.Black, Color.Black)),
                Triple(PillThemeStyle.GLASS_EDGE, if (isTurkish) "Cam kenar" else "Glass Edge", listOf(Color(0xFF3A3A3C), Color(0xAAFFFFFF))),
                Triple(PillThemeStyle.THIN_LINE, if (isTurkish) "İnce çizgi" else "Thin Line", listOf(Color(0xFF1C1C1E), Color(0xFF636366))),
                Triple(PillThemeStyle.MODULE_COLOR, if (isTurkish) "Modül rengi" else "Module Color", listOf(c.green, Color(0xFF0B2E17))),
                Triple(PillThemeStyle.NEON, "Neon", listOf(c.teal, c.blue)),
                Triple(PillThemeStyle.GRAPHITE, if (isTurkish) "Grafit" else "Graphite", listOf(Color(0xFF3C4048), Color(0xFF1C1E22))),
                Triple(PillThemeStyle.NIGHT, if (isTurkish) "Gece" else "Night", listOf(Color(0xFF1A2542), Color(0xFF090D18)))
            )
            ThemeChipGrid(
                items = classics,
                selectedStyle = settings.pillTheme,
                onSelect = { style -> onUpdate { it.copy(pillTheme = style) } }
            )
        }

        // Independent Card Themes (8)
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
                if (idx > 0) CupertinoDivider(startIndentDp = 14)
                val selected = settings.cardTheme == style
                CupertinoSettingRow(
                    title = label,
                    showChevron = false,
                    onClick = {
                        if (style == CardThemeStyle.CUSTOM_STUDIO) {
                            onUpdate { it.copy(cardTheme = style) }
                            onOpenStudio()
                        } else {
                            onUpdate { it.copy(cardTheme = style) }
                        }
                    },
                    trailing = {
                        if (selected) Icon(Icons.Rounded.Check, null, tint = c.blue, modifier = Modifier.size(20.dp))
                    }
                )
            }
            if (settings.cardTheme == CardThemeStyle.DEONIT_DESIGN) {
                CupertinoDivider(startIndentDp = 14)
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
            CupertinoDivider(startIndentDp = 14)
            CupertinoSliderRow(
                title = if (isTurkish) "Parlama Şiddeti" else "Glow Intensity",
                value = settings.glowIntensity,
                valueRange = 0f..1f,
                valueLabel = "${(settings.glowIntensity * 100).toInt()}%",
                onValueChange = { v -> onUpdate { it.copy(glowIntensity = v) } }
            )
            CupertinoDivider(startIndentDp = 14)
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
private fun ThemeChipGrid(
    items: List<Triple<PillThemeStyle, String, List<Color>>>,
    selectedStyle: PillThemeStyle,
    onSelect: (PillThemeStyle) -> Unit
) {
    val c = CupertinoTheme.colors
    Column(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.chunked(2).forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { (style, label, colors) ->
                    val selected = style == selectedStyle
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) c.blue.copy(alpha = 0.14f) else c.secondaryCard.copy(alpha = 0.5f))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) c.blue else c.separator.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelect(style) }
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 68.dp, height = 22.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(Color.Black)
                                .border(
                                    width = 2.dp,
                                    brush = Brush.horizontalGradient(colors),
                                    shape = RoundedCornerShape(11.dp)
                                )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(label, color = c.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, maxLines = 1)
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}
