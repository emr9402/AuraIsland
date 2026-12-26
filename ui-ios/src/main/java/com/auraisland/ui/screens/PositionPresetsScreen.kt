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
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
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
import com.auraisland.core.model.AuraSettings
import com.auraisland.overlay.ui.IslandPreviewWidget
import com.auraisland.presets.DevicePresetRepository
import com.auraisland.presets.model.DevicePreset
import com.auraisland.ui.components.CupertinoDivider
import com.auraisland.ui.components.CupertinoGroupedSection
import com.auraisland.ui.components.CupertinoScaffold
import com.auraisland.ui.components.CupertinoSettingRow
import com.auraisland.ui.components.CupertinoSliderRow
import com.auraisland.ui.theme.CupertinoTheme

@Composable
fun PositionPresetsScreen(
    settings: AuraSettings,
    presetRepository: DevicePresetRepository,
    isTurkish: Boolean,
    onUpdate: ((AuraSettings) -> AuraSettings) -> Unit,
    onAutoDetectCutout: () -> Unit,
    onBack: () -> Unit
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
            it.copy(
                selectedPresetId = preset.id,
                offsetXDp = preset.offsetXDp,
                offsetYDp = preset.offsetYDp,
                compactWidthDp = preset.compactWidthDp,
                compactHeightDp = preset.compactHeightDp,
                cornerRadiusDp = preset.cornerRadiusDp
            )
        }
    }

    CupertinoScaffold(
        title = if (isTurkish) "Konum & Profiller" else "Position & Presets",
        backLabel = if (isTurkish) "Ayarlar" else "Settings",
        onBack = onBack
    ) {
        IslandPreviewWidget(
            settings = settings,
            isTurkish = isTurkish,
            showDemoChips = false,
            modifier = Modifier.padding(bottom = 18.dp)
        )

        CupertinoGroupedSection(
            header = if (isTurkish) "Otomatik Hizalama" else "Auto Alignment"
        ) {
            CupertinoSettingRow(
                title = if (isTurkish) "DisplayCutout ile Otomatik Algıla" else "Auto-Detect via DisplayCutout",
                subtitle = if (isTurkish) "Kamera deliğini doğrudan donanımdan ölçer" else "Reads physical camera cutout bounds",
                icon = Icons.Rounded.AutoFixHigh,
                iconColor = c.blue,
                showChevron = false,
                onClick = onAutoDetectCutout
            )
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Manuel İnce Ayar (dp)" else "Manual Fine-Tuning (dp)"
        ) {
            CupertinoSliderRow(
                title = if (isTurkish) "Yatay Konum (X)" else "Horizontal Offset (X)",
                value = settings.offsetXDp,
                valueRange = -160f..160f,
                valueLabel = "%.1f dp".format(settings.offsetXDp),
                onValueChange = { v -> onUpdate { it.copy(offsetXDp = v) } }
            )
            CupertinoDivider(startIndentDp = 14)
            CupertinoSliderRow(
                title = if (isTurkish) "Dikey Konum (Y)" else "Vertical Offset (Y)",
                value = settings.offsetYDp,
                valueRange = 0f..48f,
                valueLabel = "%.1f dp".format(settings.offsetYDp),
                onValueChange = { v -> onUpdate { it.copy(offsetYDp = v) } }
            )
            CupertinoDivider(startIndentDp = 14)
            CupertinoSliderRow(
                title = if (isTurkish) "Genişlik" else "Compact Width",
                value = settings.compactWidthDp,
                valueRange = 90f..240f,
                valueLabel = "%.0f dp".format(settings.compactWidthDp),
                onValueChange = { v -> onUpdate { it.copy(compactWidthDp = v) } }
            )
            CupertinoDivider(startIndentDp = 14)
            CupertinoSliderRow(
                title = if (isTurkish) "Yükseklik" else "Compact Height",
                value = settings.compactHeightDp,
                valueRange = 28f..52f,
                valueLabel = "%.0f dp".format(settings.compactHeightDp),
                onValueChange = { v -> onUpdate { it.copy(compactHeightDp = v) } }
            )
            CupertinoDivider(startIndentDp = 14)
            CupertinoSliderRow(
                title = if (isTurkish) "Köşe Yuvarlaklığı" else "Corner Radius",
                value = settings.cornerRadiusDp,
                valueRange = 12f..32f,
                valueLabel = "%.0f dp".format(settings.cornerRadiusDp),
                onValueChange = { v -> onUpdate { it.copy(cornerRadiusDp = v) } }
            )
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Hazır Cihaz Veritabanı (${filteredPresets.size})" else "Device Preset Database (${filteredPresets.size})"
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(if (isTurkish) "Model ara (S25 Ultra, Mate 60, Pixel...)" else "Search model (S25 Ultra, Mate 60, Pixel...)")
                    },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BrandChip(
                        label = if (isTurkish) "Tümü" else "All",
                        selected = selectedBrand == null,
                        onClick = { selectedBrand = null }
                    )
                    brands.forEach { brand ->
                        BrandChip(
                            label = brand,
                            selected = selectedBrand == brand,
                            onClick = { selectedBrand = brand }
                        )
                    }
                }
            }

            filteredPresets.forEachIndexed { index, preset ->
                if (index > 0) CupertinoDivider(startIndentDp = 14)
                val isSelected = settings.selectedPresetId == preset.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { applyPreset(preset) }
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${preset.brand} · ${preset.modelName}",
                            color = c.label,
                            fontSize = 15.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                        Text(
                            text = "${preset.cutoutType.name} · X:${preset.offsetXDp.toInt()} Y:${preset.offsetYDp.toInt()} · ${preset.compactWidthDp.toInt()}×${preset.compactHeightDp.toInt()}",
                            color = c.secondaryLabel,
                            fontSize = 11.sp
                        )
                    }
                    if (isSelected) {
                        Icon(Icons.Rounded.Check, null, tint = c.blue, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val c = CupertinoTheme.colors
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) c.blue else c.secondaryCard)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else c.label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
