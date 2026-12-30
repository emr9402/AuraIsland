package com.auraisland.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Earbuds
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraisland.core.battery.BatteryAdvisor
import com.auraisland.core.battery.BatteryRating
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.IdleDisplayMode
import com.auraisland.core.update.UpdateInfo
import com.auraisland.overlay.ui.PreviewDemoMode
import com.auraisland.ui.components.CupertinoDivider
import com.auraisland.ui.components.CupertinoGroupedSection
import com.auraisland.ui.components.CupertinoScaffold
import com.auraisland.ui.components.CupertinoSearchCircleButton
import com.auraisland.ui.components.CupertinoSegmentedControl
import com.auraisland.ui.components.CupertinoSettingRow
import com.auraisland.ui.components.CupertinoSwitchRow
import com.auraisland.ui.theme.CupertinoTheme

@Composable
fun IslandTabScreen(
    settings: AuraSettings,
    permissions: PermissionStatus,
    appVersionName: String = "3.2.0",
    isTurkish: Boolean,
    updateInfo: UpdateInfo?,
    updateDownloadProgress: Float?,
    onDownloadUpdate: () -> Unit,
    onOpenSearch: () -> Unit,
    onUpdate: ((AuraSettings) -> AuraSettings) -> Unit,
    onNavigateWizard: () -> Unit,
    onOpenBatteryAdvisor: () -> Unit,
    onTriggerDemoOnIsland: (PreviewDemoMode) -> Unit,
    onShowAllPreview: () -> Unit,
    onClearIsland: () -> Unit
) {
    val c = CupertinoTheme.colors
    val overlayReady = permissions.accessibilityEnabled || permissions.overlayPermissionGranted
    val allReady = overlayReady && permissions.notificationListenerEnabled
    val battery = BatteryAdvisor.evaluate(settings)
    val batteryLabel = when (battery.rating) {
        BatteryRating.EXCELLENT -> if (isTurkish) "Mükemmel" else "Excellent"
        BatteryRating.GOOD -> if (isTurkish) "Uygun" else "Good"
        BatteryRating.HIGH_DRAIN -> if (isTurkish) "Yüksek" else "High"
    }

    CupertinoScaffold(
        title = "AuraIsland",
        subtitle = if (isTurkish) "v$appVersionName · Dinamik Ada Ayarları" else "v$appVersionName · Dynamic Island Settings",
        trailingAction = { CupertinoSearchCircleButton(onClick = onOpenSearch) }
    ) {
        if (updateInfo != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.blue.copy(alpha = 0.14f))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.SystemUpdate, null, tint = c.blue, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (isTurkish) "Güncelleme Mevcut: v${updateInfo.versionName}" else "Update Available: v${updateInfo.versionName}",
                            color = c.label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold
                        )
                        if (updateInfo.releaseNotes.isNotBlank()) {
                            Text(
                                updateInfo.releaseNotes,
                                color = c.secondaryLabel, fontSize = 12.sp, maxLines = 2
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                if (updateDownloadProgress != null) {
                    LinearProgressIndicator(
                        progress = { updateDownloadProgress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                        color = c.blue
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "${(updateDownloadProgress * 100).toInt()}% indiriliyor...",
                        color = c.blue, fontSize = 11.sp, fontWeight = FontWeight.Medium
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(c.blue)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onDownloadUpdate
                            )
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (isTurkish) "Güncelle / APK İndir" else "Update / Download APK",
                            color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Compact iOS Status Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(if (allReady && settings.enabled) c.green.copy(alpha = 0.14f) else c.orange.copy(alpha = 0.14f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onNavigateWizard
                )
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(8.dp).background(if (allReady && settings.enabled) c.green else c.orange, CircleShape))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                when {
                    allReady && settings.enabled -> if (isTurkish) "Dinamik Ada aktif ve hazır" else "Dynamic Island active & ready"
                    !settings.enabled -> if (isTurkish) "Dinamik Ada kapalı" else "Dynamic Island disabled"
                    else -> if (isTurkish) "İzinler eksik — Kurulum Sihirbazı" else "Permissions needed — Setup Wizard"
                },
                color = if (allReady && settings.enabled) c.green else c.orange,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp
            )
        }

        CupertinoGroupedSection(header = if (isTurkish) "Genel" else "General") {
            CupertinoSwitchRow(
                title = if (isTurkish) "Dinamik Ada'yı Etkinleştir" else "Enable Dynamic Island",
                checked = settings.enabled,
                onCheckedChange = { on -> onUpdate { it.copy(enabled = on) } },
                icon = Icons.Rounded.AutoAwesome,
                iconColor = c.green
            )
            CupertinoDivider()
            CupertinoSettingRow(
                title = if (isTurkish) "Pil Önerileri" else "Battery Tips",
                subtitle = if (isTurkish) "Canlı pil puanı & tek tık OLED modu" else "Live battery score & 1-tap OLED eco",
                valueText = batteryLabel,
                icon = Icons.Rounded.BatterySaver,
                iconColor = when (battery.rating) {
                    BatteryRating.EXCELLENT -> c.green
                    BatteryRating.GOOD -> c.orange
                    BatteryRating.HIGH_DRAIN -> c.red
                },
                onClick = onOpenBatteryAdvisor
            )
            CupertinoDivider()
            CupertinoSettingRow(
                title = if (isTurkish) "İzin ve Kurulum Sihirbazı" else "Permissions & Setup Wizard",
                valueText = if (allReady) (if (isTurkish) "Hazır" else "Ready") else (if (isTurkish) "Gerekli" else "Needed"),
                icon = Icons.Rounded.VerifiedUser,
                iconColor = if (allReady) c.green else c.orange,
                onClick = onNavigateWizard
            )
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Boşta Görünüm Modu" else "Idle Display Mode",
            footer = if (isTurkish) {
                "Hap: Her zaman görünür · Gizli: Görünmez ama dokunmaya tepki verir · Kapalı: Yalnızca etkinlik geldiğinde çıkar."
            } else {
                "Pill: Always visible · Hidden: Invisible but touchable · Off: Inactive until an event arrives."
            }
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                CupertinoSegmentedControl(
                    items = IdleDisplayMode.entries,
                    selectedItem = settings.idleDisplayMode,
                    labelProvider = {
                        when (it) {
                            IdleDisplayMode.PILL -> if (isTurkish) "Hap" else "Pill"
                            IdleDisplayMode.HIDDEN -> if (isTurkish) "Gizli" else "Hidden"
                            IdleDisplayMode.OFF -> if (isTurkish) "Kapalı" else "Off"
                        }
                    },
                    onItemSelected = { mode ->
                        onUpdate { it.copy(idleDisplayMode = mode, hideWhenIdle = mode != IdleDisplayMode.PILL) }
                    }
                )
            }
        }

        CupertinoGroupedSection(header = if (isTurkish) "Toplu Test" else "Batch Test") {
            CupertinoSettingRow(
                title = if (isTurkish) "Hepsini birlikte göster" else "Show all together",
                subtitle = if (isTurkish) "Kayıt, navigasyon, arama ve müzik aynı anda" else "Test multi-activity bubble switching",
                icon = Icons.Rounded.Layers,
                iconColor = c.blue,
                onClick = onShowAllPreview
            )
            CupertinoDivider()
            CupertinoSettingRow(
                title = if (isTurkish) "Adayı Temizle" else "Clear Island",
                subtitle = if (isTurkish) "Aktif tüm canlı önizlemeleri kapat" else "Dismiss all active previews",
                icon = Icons.Rounded.DeleteOutline,
                iconColor = c.red,
                onClick = onClearIsland
            )
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Canlı Önizleme (Gerçek Adada Test Et)" else "Live Preview (Test on Real Island)"
        ) {
            val previewRows = listOf(
                Triple(PreviewDemoMode.MEDIA, Icons.Rounded.MusicNote, c.pink),
                Triple(PreviewDemoMode.DOCK, Icons.Rounded.GridView, c.blue),
                Triple(PreviewDemoMode.FLASHLIGHT, Icons.Rounded.FlashlightOn, Color(0xFFFFB300)),
                Triple(PreviewDemoMode.CHARGING, Icons.Rounded.BatteryChargingFull, c.green),
                Triple(PreviewDemoMode.RECORDING, Icons.Rounded.Mic, c.red),
                Triple(PreviewDemoMode.TIMER, Icons.Rounded.Timer, c.orange),
                Triple(PreviewDemoMode.LIVE_SCORE, Icons.Rounded.SportsSoccer, c.green),
                Triple(PreviewDemoMode.NAVIGATION, Icons.Rounded.Navigation, c.blue),
                Triple(PreviewDemoMode.NOTIFICATION, Icons.Rounded.Notifications, c.pink),
                Triple(PreviewDemoMode.WHATSAPP, Icons.Rounded.ChatBubble, Color(0xFF25D366)),
                Triple(PreviewDemoMode.EARBUDS, Icons.Rounded.Earbuds, c.teal),
                Triple(PreviewDemoMode.OVER_EAR, Icons.Rounded.Headphones, c.indigo),
                Triple(PreviewDemoMode.CAR, Icons.Rounded.DirectionsCar, c.green),
                Triple(PreviewDemoMode.CALL, Icons.Rounded.Call, c.green),
                Triple(PreviewDemoMode.FACE_ID, Icons.Rounded.Face, c.teal)
            )
            previewRows.forEachIndexed { idx, (demo, icon, col) ->
                if (idx > 0) CupertinoDivider()
                CupertinoSettingRow(
                    title = if (isTurkish) demo.labelTr else demo.labelEn,
                    valueText = if (isTurkish) "Dene" else "Test",
                    icon = icon,
                    iconColor = col,
                    onClick = { onTriggerDemoOnIsland(demo) }
                )
            }
        }
    }
}
