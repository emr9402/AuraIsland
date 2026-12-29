package com.auraisland.overlay.ui

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import com.auraisland.core.model.AnchorMode
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.BluetoothDeviceCategory
import com.auraisland.core.model.ExpansionLayoutStyle
import com.auraisland.core.model.FaceIdStatus
import com.auraisland.core.model.HeadphoneBrand
import com.auraisland.core.model.IslandMode
import com.auraisland.core.model.IslandUiState
import com.auraisland.core.model.LiveActivity
import com.auraisland.core.model.NavDirection

enum class PreviewDemoMode(val labelTr: String, val labelEn: String) {
    MEDIA("Müzik", "Media"),
    DOCK("Dock", "Dock"),
    FLASHLIGHT("Fener", "Torch"),
    CHARGING("Şarj", "Charging"),
    RECORDING("Kayıt", "Record"),
    TIMER("Zamanlayıcı", "Timer"),
    LIVE_SCORE("Canlı Skor", "Score"),
    NAVIGATION("Navigasyon", "Nav"),
    NOTIFICATION("Bildirim", "Notif"),
    WHATSAPP("WhatsApp", "WhatsApp"),
    EARBUDS("Kulaklık", "Earbuds"),
    OVER_EAR("Kafa Üstü", "Headset"),
    CAR("Araç", "Car BT"),
    CALL("Arama", "Call"),
    FACE_ID("Yüz Tanıma", "Face ID")
}

object DemoActivityFactory {
    fun build(demo: PreviewDemoMode, settings: AuraSettings): LiveActivity {
        val now = SystemClock.elapsedRealtime()
        return when (demo) {
            PreviewDemoMode.MEDIA -> LiveActivity.MediaActivity(
                packageName = "com.spotify.music",
                title = "Midnight City",
                artist = "M83 · Hurry Up, We're Dreaming",
                isPlaying = true,
                durationMs = 250_000L,
                positionMs = 105_000L,
                positionUpdatedAtElapsedMs = now,
                dominantColorArgb = 0xFF1DB954
            )
            PreviewDemoMode.DOCK -> LiveActivity.QuickDockActivity()
            PreviewDemoMode.FLASHLIGHT -> LiveActivity.FlashlightActivity(
                isOn = true,
                level = 3,
                supportsVariableStrength = true
            )
            PreviewDemoMode.CHARGING -> LiveActivity.ChargingActivity(
                level = 76,
                isCharging = true,
                isFastCharging = true,
                estimatedWatts = 24,
                voltageMv = 4_100,
                temperatureTenthsC = 315,
                currentMa = 5_850,
                estimatedChargeTimeMinutes = 45,
                animationStyle = settings.chargingAnimationStyle
            )
            PreviewDemoMode.RECORDING -> LiveActivity.RecordingActivity(
                label = "Ekran kaydı",
                startedAtElapsedMs = now - 36_000L,
                accumulatedMs = 0L,
                isRecording = true,
                isPaused = false
            )
            PreviewDemoMode.TIMER -> LiveActivity.TimerActivity(
                label = "Zamanlayıcı",
                endAtElapsedMs = now + 251_000L,
                totalDurationMs = 300_000L,
                remainingMsWhenPaused = 251_000L,
                isRunning = true
            )
            PreviewDemoMode.LIVE_SCORE -> LiveActivity.LiveScoreActivity(
                homeTeam = "GS",
                awayTeam = "FB",
                homeScore = 2,
                awayScore = 1,
                minuteText = "78'",
                league = "Süper Lig"
            )
            PreviewDemoMode.NAVIGATION -> LiveActivity.NavigationActivity(
                roadName = "Atatürk Caddesi",
                maneuverText = "Sağa dön",
                distanceText = "350 m",
                etaText = "12 dk",
                remainingDistanceText = "4,2 km",
                arrivalTimeText = "23:58",
                direction = NavDirection.RIGHT
            )
            PreviewDemoMode.NOTIFICATION -> LiveActivity.NotificationActivity(
                id = "demo_notif",
                key = "demo_notif",
                packageName = "com.instagram.android",
                appName = "Instagram",
                senderName = "Mert Kaya",
                groupName = null,
                messageText = "Yeni fotoğrafını beğendi",
                dominantColorArgb = 0xFFE1306C
            )
            PreviewDemoMode.WHATSAPP -> LiveActivity.NotificationActivity(
                id = "demo_wa",
                key = "demo_wa",
                packageName = "com.whatsapp",
                appName = "WhatsApp",
                senderName = "Ayşe Yılmaz",
                groupName = "Arkadaşlar",
                messageText = "Akşam buluşuyor muyuz? Harika olacak!",
                isGroup = true,
                hasQuickReply = true,
                dominantColorArgb = 0xFF25D366,
                actionLabels = listOf("Cevapla", "Okundu")
            )
            PreviewDemoMode.EARBUDS -> LiveActivity.BluetoothActivity(
                deviceName = "Soundcore Liberty 4 NC",
                batteryLevel = 90,
                isConnected = true,
                brand = HeadphoneBrand.ANKER_SOUNDCORE,
                category = BluetoothDeviceCategory.TWS_EARBUDS,
                leftBattery = 100,
                rightBattery = 90,
                caseBattery = 40
            )
            PreviewDemoMode.OVER_EAR -> LiveActivity.BluetoothActivity(
                deviceName = "JBL Tune 570BT",
                batteryLevel = 74,
                isConnected = true,
                brand = HeadphoneBrand.JBL,
                category = BluetoothDeviceCategory.OVER_EAR_HEADPHONES
            )
            PreviewDemoMode.CAR -> LiveActivity.BluetoothActivity(
                deviceName = "Araç Multimedia",
                batteryLevel = null,
                isConnected = true,
                brand = HeadphoneBrand.GENERIC,
                category = BluetoothDeviceCategory.CAR_AUDIO
            )
            PreviewDemoMode.CALL -> LiveActivity.CallActivity(
                id = "demo_call",
                key = "demo_call",
                callerName = "Zeynep Demir",
                subtitle = "WhatsApp sesli arama",
                appName = "WhatsApp",
                packageName = "com.whatsapp",
                isIncoming = true,
                startedAtElapsedMs = now,
                canAnswer = true,
                canDecline = true
            )
            PreviewDemoMode.FACE_ID -> LiveActivity.FaceIdActivity(status = FaceIdStatus.SCANNING)
        }
    }
}

/**
 * Interactive anchor-aware live preview embedded inside the 5-tab iOS Settings UI.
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
    var previewTorchLevel by remember { mutableIntStateOf(3) }
    var previewRecordingPaused by remember { mutableStateOf(false) }
    var previewFaceUnlocked by remember { mutableStateOf(false) }

    val anchor = settings.resolvedAnchor()
    val alignment = when {
        expanded || selectedDemo == PreviewDemoMode.DOCK -> Alignment.TopCenter
        anchor == AnchorMode.LEFT_EDGE -> Alignment.TopStart
        anchor == AnchorMode.RIGHT_EDGE -> Alignment.TopEnd
        else -> Alignment.TopCenter
    }

    val demoState = remember(selectedDemo, expanded, settings.chargingAnimationStyle, previewTorchLevel, previewRecordingPaused, previewFaceUnlocked) {
        val baseActivity = DemoActivityFactory.build(selectedDemo, settings)
        val activity = when (baseActivity) {
            is LiveActivity.FlashlightActivity -> baseActivity.copy(isOn = previewTorchLevel > 0, level = previewTorchLevel)
            is LiveActivity.RecordingActivity -> baseActivity.copy(isPaused = previewRecordingPaused)
            is LiveActivity.FaceIdActivity -> baseActivity.copy(status = if (previewFaceUnlocked) FaceIdStatus.UNLOCKED else FaceIdStatus.SCANNING)
            else -> baseActivity
        }
        IslandUiState(
            mode = if (expanded || selectedDemo == PreviewDemoMode.DOCK) IslandMode.EXPANDED else IslandMode.COMPACT,
            primaryActivity = activity,
            activeActivities = listOf(activity),
            isTorchOn = previewTorchLevel > 0,
            torchLevel = previewTorchLevel
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                brush = Brush.linearGradient(
                    listOf(Color(0xFF141E30), Color(0xFF243B55), Color(0xFF3E6A75))
                )
            )
            .padding(vertical = 16.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val isDetached = settings.expansionLayoutStyle != ExpansionLayoutStyle.CLASSIC
        val previewHeight = when {
            demoState.mode == IslandMode.EXPANDED && isDetached -> 244.dp
            demoState.mode == IslandMode.EXPANDED -> 196.dp
            else -> 58.dp
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(previewHeight)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    if (expanded) expanded = false
                },
            contentAlignment = alignment
        ) {
            DynamicIslandView(
                uiState = demoState,
                settings = settings,
                onGesture = {
                    if (selectedDemo == PreviewDemoMode.FACE_ID) {
                        previewFaceUnlocked = !previewFaceUnlocked
                    }
                    expanded = !expanded
                },
                onExpand = { expanded = true },
                onCollapse = { expanded = false },
                onDismiss = { expanded = false },
                onSetTorchLevel = { lvl -> previewTorchLevel = lvl },
                onToggleRecordingPause = { previewRecordingPaused = !previewRecordingPaused },
                onStopRecording = { expanded = false },
                onExitNavigation = { expanded = false },
                modifier = Modifier.padding(
                    top = (settings.offsetYDp * 0.15f).coerceIn(0f, 6f).dp,
                    start = if (alignment == Alignment.TopStart) settings.cutoutEdgeMarginDp.coerceIn(4f, 20f).dp else 0.dp,
                    end = if (alignment == Alignment.TopEnd) settings.cutoutEdgeMarginDp.coerceIn(4f, 20f).dp else 0.dp
                )
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isTurkish) {
                when (anchor) {
                    AnchorMode.LEFT_EDGE -> "Sol Kenar (P40) · Sağa Uzar · Dokun veya aşağı çek"
                    AnchorMode.RIGHT_EDGE -> "Sağ Kenar · Sola Uzar · Dokun veya aşağı çek"
                    else -> "Merkez Kamera · Dokun veya aşağı çek"
                }
            } else {
                "Anchor: ${anchor.name} · Tap or pull down to expand"
            },
            color = Color.White.copy(alpha = 0.78f),
            fontSize = 11.sp
        )

        if (showDemoChips) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                listOf(
                    PreviewDemoMode.MEDIA,
                    PreviewDemoMode.WHATSAPP,
                    PreviewDemoMode.CHARGING,
                    PreviewDemoMode.EARBUDS,
                    PreviewDemoMode.CALL,
                    PreviewDemoMode.FACE_ID,
                    PreviewDemoMode.DOCK
                ).forEach { demo ->
                    val selected = demo == selectedDemo
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) Color.White else Color.Black.copy(alpha = 0.28f))
                            .iosSpringClickable(pressScale = 0.94f) {
                                selectedDemo = demo
                                expanded = demo == PreviewDemoMode.DOCK
                            }
                            .padding(horizontal = 11.dp, vertical = 5.dp)
                    ) {
                        Text(
                            if (isTurkish) demo.labelTr else demo.labelEn,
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
