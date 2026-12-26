package com.auraisland.ui.screens

import android.os.SystemClock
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.CardThemeStyle
import com.auraisland.core.model.CustomDesignConfig
import com.auraisland.core.model.IslandMode
import com.auraisland.core.model.IslandUiState
import com.auraisland.core.model.LiveActivity
import com.auraisland.overlay.ui.DynamicIslandView
import com.auraisland.ui.components.CupertinoDivider
import com.auraisland.ui.components.CupertinoGroupedSection
import com.auraisland.ui.components.CupertinoScaffold
import com.auraisland.ui.components.CupertinoSegmentedControl
import com.auraisland.ui.components.CupertinoSliderRow
import com.auraisland.ui.components.CupertinoSwitchRow
import com.auraisland.ui.theme.CupertinoTheme

private val StudioBaseColors = listOf(
    0xFF141824L,
    0xFF000000L,
    0xFF1E293BL,
    0xFF2B1B3DL,
    0xFF0E2F26L,
    0xFF3A1D28L,
    0xFF2F2414L,
    0xFF1E2A45L
)

@Composable
fun CustomDesignStudioScreen(
    settings: AuraSettings,
    isTurkish: Boolean,
    onSave: (CustomDesignConfig) -> Unit,
    onTestOnIsland: (CustomDesignConfig) -> Unit,
    onBack: () -> Unit
) {
    val c = CupertinoTheme.colors
    var draft by remember { mutableStateOf(settings.customDesign) }
    var wallpaperMode by remember { mutableIntStateOf(0) } // 0=Colorful, 1=Light, 2=Dark
    var isPlaying by remember { mutableStateOf(true) }

    val draftSettings = remember(settings, draft) {
        settings.copy(cardTheme = CardThemeStyle.CUSTOM_STUDIO, customDesign = draft)
    }

    val studioState = remember(isPlaying) {
        IslandUiState(
            mode = IslandMode.EXPANDED,
            primaryActivity = LiveActivity.MediaActivity(
                packageName = "com.spotify.music",
                title = "Blinding Lights",
                artist = "The Weeknd · After Hours",
                isPlaying = isPlaying,
                durationMs = 200_000L,
                positionMs = 68_000L,
                positionUpdatedAtElapsedMs = SystemClock.elapsedRealtime(),
                dominantColorArgb = 0xFFFF375F
            )
        )
    }

    val wallpaperBrush = when (wallpaperMode) {
        0 -> Brush.linearGradient(listOf(Color(0xFF4158D0), Color(0xFFC850C0), Color(0xFFFFCC70)))
        1 -> Brush.linearGradient(listOf(Color(0xFFE5EAF5), Color(0xFFF8F9FD), Color(0xFFD7E1EC)))
        else -> Brush.linearGradient(listOf(Color(0xFF0A0C12), Color(0xFF141824), Color(0xFF050608)))
    }

    CupertinoScaffold(
        title = if (isTurkish) "Kendi Tasarımın" else "Custom Design Studio",
        backLabel = if (isTurkish) "Görünüm" else "Appearance",
        onBack = onBack
    ) {
        // Wallpaper Switcher
        CupertinoSegmentedControl(
            items = listOf(0, 1, 2),
            selectedItem = wallpaperMode,
            labelProvider = {
                when (it) {
                    0 -> if (isTurkish) "Renkli" else "Colorful"
                    1 -> if (isTurkish) "Açık" else "Light"
                    else -> if (isTurkish) "Koyu" else "Dark"
                }
            },
            onItemSelected = { wallpaperMode = it }
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Live Studio Music Card Preview (squiggly seekbar + rising/receding album glow)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(wallpaperBrush)
                .padding(vertical = 18.dp, horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            DynamicIslandView(
                uiState = studioState,
                settings = draftSettings,
                onMediaPlayPause = { isPlaying = !isPlaying }
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            if (isTurkish) "Oynat/Duraklat butonuna basarak albüm ışımasının yükselip çekilmesini test edin."
            else "Tap Play/Pause to preview the rising/receding album glow.",
            color = c.secondaryLabel, fontSize = 11.sp
        )
        Spacer(modifier = Modifier.height(16.dp))

        CupertinoGroupedSection(header = if (isTurkish) "Taban Rengi" else "Base Color") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StudioBaseColors.forEach { argb ->
                    val selected = draft.baseColorArgb == argb
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(argb))
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) c.blue else c.separator,
                                shape = CircleShape
                            )
                            .clickable { draft = draft.copy(baseColorArgb = argb) }
                    )
                }
            }
            CupertinoDivider(startIndentDp = 14)
            CupertinoSliderRow(
                title = if (isTurkish) "Opaklık" else "Opacity",
                value = draft.opacity,
                valueRange = 0.25f..1.0f,
                valueLabel = "${(draft.opacity * 100).toInt()}%",
                onValueChange = { v -> draft = draft.copy(opacity = v) }
            )
        }

        CupertinoGroupedSection(header = if (isTurkish) "Efektler" else "Effects") {
            CupertinoSwitchRow(
                title = if (isTurkish) "Albüm / Modül Işıması" else "Album / Module Glow",
                subtitle = if (isTurkish) "Kapak rengi kartın altından yükselir, müzik durunca çekilir" else "Glow rises while playing and recedes when paused",
                checked = draft.albumGlowEnabled,
                onCheckedChange = { on -> draft = draft.copy(albumGlowEnabled = on) }
            )
            CupertinoDivider(startIndentDp = 14)
            CupertinoSwitchRow(
                title = if (isTurkish) "Cam Kenar Parlaklığı (1px)" else "Glass Rim Shine (1px)",
                subtitle = if (isTurkish) "Parlayan ince cam kenar ve cam hap butonlar" else "Shining 1px rim & frosted glass pill buttons",
                checked = draft.glassRimGlowEnabled,
                onCheckedChange = { on -> draft = draft.copy(glassRimGlowEnabled = on) }
            )
            CupertinoDivider(startIndentDp = 14)
            CupertinoSwitchRow(
                title = if (isTurkish) "Üst Işık Çizgisi" else "Top Specular Hairline",
                checked = draft.topHighlightLine,
                onCheckedChange = { on -> draft = draft.copy(topHighlightLine = on) }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.secondaryCard)
                    .clickable { onTestOnIsland(draft) }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (isTurkish) "Adada Dene" else "Test on Island",
                    color = c.label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.blue)
                    .clickable { onSave(draft); onBack() }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (isTurkish) "Kaydet" else "Save",
                    color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
