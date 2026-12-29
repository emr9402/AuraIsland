package com.auraisland.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraisland.core.model.AnchorMode
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.CutoutPlacementMode
import com.auraisland.overlay.ui.IslandPreviewWidget
import com.auraisland.presets.DevicePresetRepository
import com.auraisland.presets.model.DevicePreset
import com.auraisland.ui.components.CupertinoDivider
import com.auraisland.ui.components.CupertinoGroupedSection
import com.auraisland.ui.components.CupertinoScaffold
import com.auraisland.ui.components.CupertinoSegmentedControl
import com.auraisland.ui.components.CupertinoSettingRow
import com.auraisland.ui.components.CupertinoStepperSliderRow
import com.auraisland.ui.components.CupertinoSwitchRow
import com.auraisland.ui.theme.CupertinoTheme
import kotlin.math.max
import kotlin.math.min

@Composable
fun PositionTabScreen(
    settings: AuraSettings,
    presetRepository: DevicePresetRepository,
    isTurkish: Boolean,
    onOpenSearch: () -> Unit,
    onUpdate: ((AuraSettings) -> AuraSettings) -> Unit,
    onAutoDetectCutout: () -> Unit
) {
    val c = CupertinoTheme.colors
    var searchQuery by remember { mutableStateOf("") }
    var selectedBrand by remember { mutableStateOf<String?>(null) }

    val brands = remember { presetRepository.getBrands() }
    val filteredPresets = remember(searchQuery, selectedBrand) {
        presetRepository.search(searchQuery, selectedBrand)
    }

    val applyPreset: (DevicePreset) -> Unit = { preset ->
        onUpdate {
            val minW = preset.compactWidthDp.coerceIn(68f, 150f)
            it.copy(
                selectedPresetId = preset.id,
                anchorMode = preset.anchorMode,
                detectedAnchor = preset.anchorMode,
                cutoutEdgeMarginDp = preset.edgeMarginDp,
                cutoutWidthDp = preset.cutoutWidthDp,
                cutoutLeftDp = 0f,
                cutoutRightDp = 0f,
                cutoutTopDp = 0f,
                cutoutBottomDp = preset.cutoutBottomDp,
                offsetXDp = preset.offsetXDp,
                offsetYDp = 0f,
                compactWidthDp = minW,
                maxCompactWidthDp = max(it.maxCompactWidthDp.coerceIn(68f, 150f), minW),
                compactHeightDp = preset.compactHeightDp,
                cornerRadiusDp = preset.cornerRadiusDp
            )
        }
    }

    CupertinoScaffold(
        title = if (isTurkish) "Konum" else "Position",
        subtitle = if (isTurkish) "Çentik yerleşimi, kamera çapası ve kompakt genişlik" else "Notch placement, anchor & compact width",
        trailingAction = {
            IconButton(onClick = onOpenSearch) {
                Icon(Icons.Rounded.Search, contentDescription = "Search", tint = c.blue)
            }
        }
    ) {
        IslandPreviewWidget(
            settings = settings,
            isTurkish = isTurkish,
            showDemoChips = false,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        CupertinoGroupedSection(
            header = if (isTurkish) "Konum Modu (Çentik Yerleşimi)" else "Placement Mode",
            footer = if (isTurkish) {
                "Çentiğin Altında (Önerilen): Ada ve kartlar DisplayCutout alt sınırının (${settings.cutoutBottomDp.toInt()} + 4 dp) hemen altında açılır; yazılar asla çentiğin arkasına gizlenmez."
            } else {
                "Below Cutout (Recommended): Places the island directly under the camera cutout so text is never obscured."
            }
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                CupertinoSegmentedControl(
                    items = CutoutPlacementMode.entries,
                    selectedItem = settings.cutoutPlacementMode,
                    labelProvider = {
                        when (it) {
                            CutoutPlacementMode.BELOW_CUTOUT -> if (isTurkish) "Çentiğin Altında" else "Below Notch"
                            CutoutPlacementMode.OVER_CUTOUT -> if (isTurkish) "Çentik Üzerinde" else "Over Notch"
                        }
                    },
                    onItemSelected = { mode -> onUpdate { it.copy(cutoutPlacementMode = mode) } }
                )
            }
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Hizalama Modu (Kenar Kamera Düzeltmesi)" else "Anchor Mode",
            footer = if (isTurkish) {
                "Huawei P40 / P40 Pro / Mate 40 gibi sol kenar kameralı cihazlarda 'Sol Kenar' modunu seçerek adanın yalnızca sağa uzamasını sağlayın."
            } else {
                "For left-corner cameras (Huawei P40 / P40 Pro / Mate 40), pick Left Edge so the island expands strictly to the right."
            }
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                CupertinoSegmentedControl(
                    items = AnchorMode.entries,
                    selectedItem = settings.anchorMode,
                    labelProvider = {
                        when (it) {
                            AnchorMode.AUTO -> if (isTurkish) "Oto" else "Auto"
                            AnchorMode.CENTER -> if (isTurkish) "Merkez" else "Center"
                            AnchorMode.LEFT_EDGE -> if (isTurkish) "Sol (P40)" else "Left"
                            AnchorMode.RIGHT_EDGE -> if (isTurkish) "Sağ" else "Right"
                        }
                    },
                    onItemSelected = { mode -> onUpdate { it.copy(anchorMode = mode) } }
                )
            }
            CupertinoDivider(startIndentDp = 16)
            CupertinoSwitchRow(
                title = if (isTurkish) "Hizalama rehberi" else "Alignment Guide",
                subtitle = if (isTurkish) "Gerçek ekranda kamera deliğinin etrafına ince yeşil halka çizer" else "Draws a thin green ring around camera cutout on screen",
                checked = settings.showAlignmentGuide,
                onCheckedChange = { on -> onUpdate { it.copy(showAlignmentGuide = on) } }
            )
            CupertinoDivider(startIndentDp = 16)
            CupertinoSwitchRow(
                title = if (isTurkish) "Kamera deliğine hizala" else "Snap to Camera Hole",
                subtitle = if (isTurkish) "Açıkken adayı otomatik olarak DisplayCutout merkezine kilitler" else "Locks island alignment automatically to detected cutout",
                checked = settings.alignToCameraHole,
                onCheckedChange = { on ->
                    if (on) {
                        onUpdate { it.copy(alignToCameraHole = true, anchorMode = AnchorMode.AUTO, offsetXDp = 0f) }
                        onAutoDetectCutout()
                    } else {
                        onUpdate { it.copy(alignToCameraHole = false) }
                    }
                }
            )
            CupertinoDivider(startIndentDp = 16)
            CupertinoSettingRow(
                title = if (isTurkish) "DisplayCutout ile Otomatik Algıla" else "Auto-Detect via DisplayCutout",
                subtitle = if (isTurkish) "Kamera koordinatı ve alt sınır: ${settings.cutoutBottomDp.toInt()} dp" else "Measures cutout bounds (${settings.cutoutBottomDp.toInt()} dp)",
                icon = Icons.Rounded.AutoFixHigh,
                iconColor = c.blue,
                showChevron = false,
                onClick = onAutoDetectCutout
            )
        }

        CupertinoGroupedSection(header = if (isTurkish) "Konum (0,5 dp hassasiyet)" else "Offset (0.5 dp precision)") {
            CupertinoStepperSliderRow(
                title = if (isTurkish) "Yatay (X)" else "Horizontal (X)",
                value = settings.offsetXDp,
                valueRange = -160f..160f,
                step = 0.5f,
                valueLabel = "%.1f dp".format(settings.offsetXDp),
                onValueChange = { v -> onUpdate { it.copy(offsetXDp = v, alignToCameraHole = v == 0f) } }
            )
            CupertinoDivider(startIndentDp = 16)
            CupertinoStepperSliderRow(
                title = if (isTurkish) "Dikey (Y ince ayar)" else "Vertical (Y offset)",
                value = settings.offsetYDp,
                valueRange = -16f..48f,
                step = 0.5f,
                valueLabel = "%.1f dp".format(settings.offsetYDp),
                onValueChange = { v -> onUpdate { it.copy(offsetYDp = v) } }
            )
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Kompakt Hap Boyutu" else "Compact Pill Size",
            footer = if (isTurkish) {
                "Durum çubuğundaki Wi-Fi, saat ve bildirim ikonlarını kapatmamak için genişliği 68–150 dp aralığında daraltabilirsiniz."
            } else {
                "Keep width within 68–150 dp so status bar Wi-Fi, clock and notification icons stay visible."
            }
        ) {
            CupertinoStepperSliderRow(
                title = if (isTurkish) "Hap yüksekliği" else "Pill height",
                value = settings.compactHeightDp,
                valueRange = 28f..50f,
                step = 0.5f,
                valueLabel = "%.1f dp".format(settings.compactHeightDp),
                onValueChange = { v -> onUpdate { it.copy(compactHeightDp = v) } }
            )
            CupertinoDivider(startIndentDp = 16)
            CupertinoStepperSliderRow(
                title = if (isTurkish) "En az genişlik" else "Minimum width",
                value = settings.compactWidthDp.coerceIn(68f, 150f),
                valueRange = 68f..150f,
                step = 0.5f,
                valueLabel = "%.1f dp".format(settings.compactWidthDp.coerceIn(68f, 150f)),
                onValueChange = { v ->
                    onUpdate { it.copy(compactWidthDp = v, maxCompactWidthDp = max(it.maxCompactWidthDp, v)) }
                }
            )
            CupertinoDivider(startIndentDp = 16)
            CupertinoStepperSliderRow(
                title = if (isTurkish) "Maksimum hap genişliği" else "Max pill width",
                value = settings.maxCompactWidthDp.coerceIn(68f, 150f),
                valueRange = 68f..150f,
                step = 0.5f,
                valueLabel = "%.1f dp".format(settings.maxCompactWidthDp.coerceIn(68f, 150f)),
                onValueChange = { v ->
                    onUpdate { it.copy(maxCompactWidthDp = v, compactWidthDp = min(it.compactWidthDp, v)) }
                }
            )
            CupertinoDivider(startIndentDp = 16)
            CupertinoStepperSliderRow(
                title = if (isTurkish) "Köşe yuvarlaklığı" else "Corner radius",
                value = settings.cornerRadiusDp,
                valueRange = 12f..34f,
                step = 0.5f,
                valueLabel = "%.1f dp".format(settings.cornerRadiusDp),
                onValueChange = { v -> onUpdate { it.copy(cornerRadiusDp = v) } }
            )
            CupertinoDivider(startIndentDp = 16)
            CupertinoSwitchRow(
                title = if (isTurkish) "Geniş kart" else "Wide expanded card",
                subtitle = if (isTurkish) "Açık kartlar ekranın iki yanına kadar genişlesin" else "Expand cards close to screen edges",
                checked = settings.wideExpandedCard,
                onCheckedChange = { on -> onUpdate { it.copy(wideExpandedCard = on) } },
                icon = Icons.Rounded.OpenInFull,
                iconColor = c.indigo
            )
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Hazır Telefon Profilleri (${filteredPresets.size})" else "Device Presets (${filteredPresets.size})"
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(if (isTurkish) "Model ara (P40, A17 5G, A36 5G, Deliksiz...)" else "Search model (P40, A17 5G, S25, No Cutout...)") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PresetBrandChip(if (isTurkish) "Tümü" else "All", selectedBrand == null) { selectedBrand = null }
                    brands.forEach { brand ->
                        PresetBrandChip(brand, selectedBrand == brand) { selectedBrand = brand }
                    }
                }
            }

            filteredPresets.forEachIndexed { idx, preset ->
                if (idx > 0) CupertinoDivider(startIndentDp = 14)
                val selected = settings.selectedPresetId == preset.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { applyPreset(preset) }
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${preset.brand} · ${preset.modelName}",
                            color = c.label, fontSize = 15.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                        val anchorTag = when (preset.anchorMode) {
                            AnchorMode.LEFT_EDGE -> "Sol Kenar →"
                            AnchorMode.RIGHT_EDGE -> "← Sağ Kenar"
                            else -> "Merkez"
                        }
                        Text(
                            "$anchorTag · ${preset.cutoutType.name} · Y:${preset.offsetYDp.toInt()} · ${preset.compactWidthDp.toInt()}×${preset.compactHeightDp.toInt()}",
                            color = c.secondaryLabel, fontSize = 11.sp
                        )
                    }
                    if (selected) Icon(Icons.Rounded.Check, null, tint = c.blue, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun PresetBrandChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val c = CupertinoTheme.colors
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) c.blue else c.secondaryCard)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(label, color = if (selected) Color.White else c.label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}
