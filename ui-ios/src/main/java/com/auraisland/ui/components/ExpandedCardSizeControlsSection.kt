package com.auraisland.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.ExpandedCardWidthPreset
import com.auraisland.core.model.UiScaleOption
import com.auraisland.ui.theme.CupertinoTheme

@Composable
fun ExpandedCardSizeControlsSection(
    settings: AuraSettings,
    isTurkish: Boolean,
    onUpdate: ((AuraSettings) -> AuraSettings) -> Unit
) {
    val c = CupertinoTheme.colors

    CupertinoGroupedSection(
        header = if (isTurkish) "Açık Kart Boyutu & Yazı" else "Expanded Card Size & Font",
        footer = if (isTurkish) {
            "Dar (272 dp) ve Normal (296 dp) ekranın iki yanından zarif boşluk bırakır; Tam Geniş ekran genişliğini doldurur."
        } else {
            "Compact (272 dp) and Normal (296 dp) leave clean side margins; Full Width fills the screen width."
        }
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(
                text = if (isTurkish) "Kart Boyutu" else "Card Size",
                color = c.secondaryLabel,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            CupertinoSegmentedControl(
                items = ExpandedCardWidthPreset.entries,
                selectedItem = settings.expandedCardWidthPreset,
                labelProvider = {
                    when (it) {
                        ExpandedCardWidthPreset.NARROW -> if (isTurkish) "Dar (272)" else "Narrow"
                        ExpandedCardWidthPreset.NORMAL -> if (isTurkish) "Normal (296)" else "Normal"
                        ExpandedCardWidthPreset.FULL_WIDTH -> if (isTurkish) "Tam Geniş" else "Full Width"
                    }
                },
                onItemSelected = { preset ->
                    onUpdate {
                        when (preset) {
                            ExpandedCardWidthPreset.NARROW -> it.copy(
                                expandedCardWidthPreset = preset,
                                expandedCardWidthDp = 272f,
                                wideExpandedCard = false
                            )
                            ExpandedCardWidthPreset.NORMAL -> it.copy(
                                expandedCardWidthPreset = preset,
                                expandedCardWidthDp = 296f,
                                wideExpandedCard = false
                            )
                            ExpandedCardWidthPreset.FULL_WIDTH -> it.copy(
                                expandedCardWidthPreset = preset,
                                wideExpandedCard = true
                            )
                        }
                    }
                }
            )
        }
        CupertinoDivider(startIndentDp = 16)
        CupertinoSwitchRow(
            title = if (isTurkish) "Geniş Kart" else "Wide Card",
            subtitle = if (isTurkish) "Açık kartlar ekranın iki yanına kadar uzasın" else "Stretch expanded cards close to screen edges",
            checked = settings.wideExpandedCard,
            onCheckedChange = { wide ->
                onUpdate {
                    it.copy(
                        wideExpandedCard = wide,
                        expandedCardWidthPreset = if (wide) {
                            ExpandedCardWidthPreset.FULL_WIDTH
                        } else if (it.expandedCardWidthDp <= 278f) {
                            ExpandedCardWidthPreset.NARROW
                        } else {
                            ExpandedCardWidthPreset.NORMAL
                        }
                    )
                }
            },
            icon = Icons.Rounded.OpenInFull,
            iconColor = c.indigo
        )
        CupertinoDivider(startIndentDp = 16)
        CupertinoStepperSliderRow(
            title = if (isTurkish) "Açık Kart Genişliği" else "Expanded Card Width",
            value = settings.expandedCardWidthDp.coerceIn(240f, 360f),
            valueRange = 240f..360f,
            step = 2f,
            valueLabel = "${settings.expandedCardWidthDp.coerceIn(240f, 360f).toInt()} dp",
            onValueChange = { w ->
                val snapped = w.coerceIn(240f, 360f)
                onUpdate {
                    it.copy(
                        expandedCardWidthDp = snapped,
                        wideExpandedCard = false,
                        expandedCardWidthPreset = if (snapped <= 278f) {
                            ExpandedCardWidthPreset.NARROW
                        } else {
                            ExpandedCardWidthPreset.NORMAL
                        }
                    )
                }
            }
        )
        CupertinoDivider(startIndentDp = 16)
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(
                text = if (isTurkish) "Açık Kart Ölçeği / Yüksekliği" else "Card Height Scale",
                color = c.secondaryLabel,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            CupertinoSegmentedControl(
                items = UiScaleOption.entries,
                selectedItem = settings.expandedCardScale,
                labelProvider = {
                    when (it) {
                        UiScaleOption.SMALL -> if (isTurkish) "Küçük" else "Small"
                        UiScaleOption.NORMAL -> "Normal"
                        UiScaleOption.LARGE -> if (isTurkish) "Büyük" else "Large"
                    }
                },
                onItemSelected = { opt -> onUpdate { it.copy(expandedCardScale = opt) } }
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (isTurkish) "Yazı Boyutu" else "Font Size",
                color = c.secondaryLabel,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            CupertinoSegmentedControl(
                items = UiScaleOption.entries,
                selectedItem = settings.cardFontScale,
                labelProvider = {
                    when (it) {
                        UiScaleOption.SMALL -> if (isTurkish) "Küçük" else "Small"
                        UiScaleOption.NORMAL -> "Normal"
                        UiScaleOption.LARGE -> if (isTurkish) "Büyük" else "Large"
                    }
                },
                onItemSelected = { opt -> onUpdate { it.copy(cardFontScale = opt) } }
            )
        }
    }
}
