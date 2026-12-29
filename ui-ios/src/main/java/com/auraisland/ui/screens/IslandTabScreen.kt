package com.auraisland.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Earbuds
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraisland.core.battery.BatteryAdvisor
import com.auraisland.core.battery.BatteryRating
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.IdleDisplayMode
import com.auraisland.core.update.UpdateInfo
import com.auraisland.overlay.ui.IslandPreviewWidget
import com.auraisland.overlay.ui.PreviewDemoMode
import com.auraisland.ui.components.CupertinoDivider
import com.auraisland.ui.components.CupertinoGroupedSection
import com.auraisland.ui.components.CupertinoScaffold
import com.auraisland.ui.components.CupertinoSegmentedControl
import com.auraisland.ui.components.CupertinoSettingRow
import com.auraisland.ui.components.CupertinoSwitchRow
import com.auraisland.ui.theme.CupertinoTheme

@Composable
fun IslandTabScreen(
    settings: AuraSettings,
    permissions: PermissionStatus,
    appVersionName: String = "3.0.0",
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
        BatteryRating.HIGH_DRAIN -> if (isTurkish) "Yüksek Tüketim" else "High Drain"
    }

    CupertinoScaffold(
        title = "AuraIsland",
        subtitle = if (isTurkish) "v$appVersionName · Dinamik Ada Kontrol Merkezi" else "v$appVersionName · Dynamic Island Control Center",
        trailingAction = {
            IconButton(onClick = onOpenSearch) {
                Icon(Icons.Rounded.Search, contentDescription = "Search", tint = c.blue)
            }
        }
    ) {
        // GitHub Releases Update Card
        if (updateInfo != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(c.blue.copy(alpha = 0.14f))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.SystemUpdate, null, tint = c.blue, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (isTurkish) "Güncelleme Mevcut: v${updateInfo.versionName}" else "Update Available: v${updateInfo.versionName}",
                            color = c.label, fontSize = 15.sp, fontWeight = FontWeight.Bold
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
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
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
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.blue)
                            .clickable { onDownloadUpdate() }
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

        // Live Embedded Preview
        IslandPreviewWidget(
            settings = settings,
            isTurkish = isTurkish,
            modifier = Modifier.padding(bottom = 14.dp)
        )

        // Status pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (allReady && settings.enabled) c.green.copy(alpha = 0.14f) else c.orange.copy(alpha = 0.14f))
                .clickable { onNavigateWizard() }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(9.dp).background(if (allReady && settings.enabled) c.green else c.orange, CircleShape))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                when {
                    allReady && settings.enabled -> if (isTurkish) "Dinamik Ada aktif ve hazır" else "Dynamic Island active & ready"
                    !settings.enabled -> if (isTurkish) "Dinamik Ada kapalı" else "Dynamic Island disabled"
                    else -> if (isTurkish) "İzinler eksik — Sihirbazı açmak için dokunun" else "Permissions needed — tap to open wizard"
                },
                color = if (allReady && settings.enabled) c.green else c.orange,
                fontSize = 13.sp, fontWeight = FontWeight.SemiBold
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

        // 3-Mode Idle Display Selector
        CupertinoGroupedSection(
            header = if (isTurkish) "Boşta Görünüm Modu" else "Idle Display Mode",
            footer = if (isTurkish) {
                "Hap: Her zaman görünür · Gizli: Görünmez ama dokunmaya tepki verir · Kapalı: Yalnızca etkinlik geldiğinde çıkar."
            } else {
                "Pill: Always visible · Hidden: Invisible but touchable · Off: Completely inactive until an event arrives."
            }
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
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

        // 15-Item Real-Island Preview Test Grid
        CupertinoGroupedSection(
            header = if (isTurkish) "Önizle — Gerçek Adada Tek Dokunuşla Test Et" else "Live Preview — Tap to Test on Island"
        ) {
            val tiles = listOf(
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
            Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                tiles.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { (demo, icon, col) ->
                            PreviewTile(
                                label = if (isTurkish) demo.labelTr else demo.labelEn,
                                icon = icon,
                                color = col,
                                onClick = { onTriggerDemoOnIsland(demo) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.4f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.blue.copy(alpha = 0.16f))
                            .clickable { onShowAllPreview() }
                            .padding(vertical = 11.dp, horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isTurkish) "Hepsini birlikte göster" else "Show all together",
                            color = c.blue,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(0.9f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.red.copy(alpha = 0.14f))
                            .clickable { onClearIsland() }
                            .padding(vertical = 11.dp, horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isTurkish) "Temizle" else "Clear",
                            color = c.red,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewTile(
    label: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = CupertinoTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(c.secondaryCard.copy(alpha = 0.55f))
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(34.dp).background(color.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(19.dp))
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(label, color = c.label, fontSize = 11.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, maxLines = 1)
    }
}
