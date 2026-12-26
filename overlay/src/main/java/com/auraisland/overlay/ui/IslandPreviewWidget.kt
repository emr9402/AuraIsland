package com.auraisland.overlay.ui

import android.os.SystemClock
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.auraisland.core.model.IslandMode
import com.auraisland.core.model.IslandUiState
import com.auraisland.core.model.LiveActivity

enum class PreviewDemoMode(val labelTr: String, val labelEn: String) {
    MEDIA("Müzik", "Media"),
    NOTIFICATION("Bildirim", "Notification"),
    CHARGING("Şarj", "Charging"),
    DUAL("Çoklu", "Dual"),
    QUICK_DOCK("Hızlı Dock", "Quick Dock")
}

/**
 * Interactive live preview embedded at the top of the iOS Settings screens so users
 * can test glass themes, borders, spotlight glow, size, and charging animations instantly.
 */
@Composable
fun IslandPreviewWidget(
    settings: AuraSettings,
    isTurkish: Boolean = true,
    showDemoChips: Boolean = true,
    initialDemo: PreviewDemoMode = PreviewDemoMode.MEDIA,
    modifier: Modifier = Modifier
) {
    var selectedDemo by remember { mutableStateOf(initialDemo) }
    var expanded by remember { mutableStateOf(false) }

    val demoState = remember(selectedDemo, expanded, settings.chargingAnimationStyle) {
        val now = SystemClock.elapsedRealtime()
        val media = LiveActivity.MediaActivity(
            packageName = "com.spotify.music",
            title = "Midnight City",
            artist = "M83 · Hurry Up, We're Dreaming",
            isPlaying = true,
            durationMs = 243_000L,
            positionMs = 74_000L,
            positionUpdatedAtElapsedMs = now,
            dominantColorArgb = 0xFF1DB954
        )
        val notif = LiveActivity.NotificationActivity(
            id = "demo_notif",
            key = "demo_notif",
            packageName = "com.whatsapp",
            appName = "WhatsApp",
            senderName = "Ayşe Yılmaz",
            groupName = "Arkadaşlar",
            messageText = "Akşam buluşuyor muyuz? Harika olacak!",
            isGroup = true,
            dominantColorArgb = 0xFF25D366,
            actionLabels = listOf("Yanıtla", "Okundu")
        )
        val charging = LiveActivity.ChargingActivity(
            level = 84,
            isCharging = true,
            isFastCharging = true,
            estimatedWatts = 67,
            animationStyle = settings.chargingAnimationStyle
        )
        val timer = LiveActivity.TimerActivity(
            label = "Kahve",
            endAtElapsedMs = now + 245_000L,
            totalDurationMs = 300_000L,
            remainingMsWhenPaused = 245_000L,
            isRunning = true
        )

        when (selectedDemo) {
            PreviewDemoMode.MEDIA -> IslandUiState(
                mode = if (expanded) IslandMode.EXPANDED else IslandMode.COMPACT,
                primaryActivity = media
            )
            PreviewDemoMode.NOTIFICATION -> IslandUiState(
                mode = if (expanded) IslandMode.EXPANDED else IslandMode.COMPACT,
                primaryActivity = notif
            )
            PreviewDemoMode.CHARGING -> IslandUiState(
                mode = if (expanded) IslandMode.EXPANDED else IslandMode.COMPACT,
                primaryActivity = charging
            )
            PreviewDemoMode.DUAL -> IslandUiState(
                mode = if (expanded) IslandMode.EXPANDED else IslandMode.MINIMAL,
                primaryActivity = media,
                secondaryActivity = timer
            )
            PreviewDemoMode.QUICK_DOCK -> IslandUiState(
                mode = IslandMode.EXPANDED,
                primaryActivity = LiveActivity.QuickDockActivity()
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                brush = Brush.linearGradient(
                    listOf(
                        Color(0xFF1C2541),
                        Color(0xFF3A506B),
                        Color(0xFF5BC0BE)
                    )
                )
            )
            .padding(vertical = 18.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (demoState.mode == IslandMode.EXPANDED) 208.dp else 68.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            DynamicIslandView(
                uiState = demoState,
                settings = settings,
                onGesture = { expanded = !expanded },
                onCollapse = { expanded = false },
                onDismiss = { expanded = false },
                modifier = Modifier.offset(
                    x = (settings.offsetXDp * 0.25f).dp.coerceIn((-48).dp, 48.dp),
                    y = 2.dp
                )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (isTurkish) "Canlı önizlemeye dokunarak genişletin" else "Tap the live preview to expand",
            color = Color.White.copy(alpha = 0.78f),
            fontSize = 11.sp
        )

        if (showDemoChips) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                PreviewDemoMode.entries.forEach { demo ->
                    val selected = demo == selectedDemo
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) Color.White else Color.Black.copy(alpha = 0.28f)
                            )
                            .clickable {
                                selectedDemo = demo
                                expanded = demo == PreviewDemoMode.QUICK_DOCK
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isTurkish) demo.labelTr else demo.labelEn,
                            color = if (selected) Color.Black else Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
