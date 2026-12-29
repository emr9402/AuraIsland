package com.auraisland.ui.screens

import android.content.Intent
import android.content.pm.PackageManager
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraisland.core.model.AppLanguage
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.ChargingAnimationStyle
import com.auraisland.core.model.FaceIdDisplayStyle
import com.auraisland.core.model.QuickToolType
import com.auraisland.overlay.ui.ChargingIndicatorCanvas
import com.auraisland.ui.components.CupertinoDivider
import com.auraisland.ui.components.CupertinoGroupedSection
import com.auraisland.ui.components.CupertinoScaffold
import com.auraisland.ui.components.CupertinoSegmentedControl
import com.auraisland.ui.components.CupertinoSettingRow
import com.auraisland.ui.components.CupertinoSwitchRow
import com.auraisland.ui.theme.CupertinoTheme

@Composable
fun ModulesTabScreen(
    settings: AuraSettings,
    appVersionName: String = "3.0.0",
    isTurkish: Boolean,
    bluetoothPermissionGranted: Boolean,
    onOpenSearch: () -> Unit,
    onOpenAllModules: () -> Unit = {},
    onUpdate: ((AuraSettings) -> AuraSettings) -> Unit,
    onRequestBluetoothPermission: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenDockEditor: () -> Unit,
    onStartStopwatch: () -> Unit
) {
    val c = CupertinoTheme.colors
    val context = LocalContext.current
    var showAppFilterDialog by remember { mutableStateOf(false) }
    var showCollisionGuide by remember { mutableStateOf(false) }

    val installedApps = remember {
        try {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            context.packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
                .map { it.activityInfo.packageName to it.loadLabel(context.packageManager).toString() }
                .distinctBy { it.first }
                .sortedBy { it.second.lowercase() }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    val activeModules = settings.activeModulesCount()

    CupertinoScaffold(
        title = if (isTurkish) "Modüller" else "Modules",
        subtitle = if (isTurkish) "Müzik, şarj, Face ID, kulaklık & bildirimler" else "Media, charging, Face ID, headphones & alerts",
        trailingAction = {
            IconButton(onClick = onOpenSearch) {
                Icon(Icons.Rounded.Search, contentDescription = "Search", tint = c.blue)
            }
        }
    ) {
        CupertinoGroupedSection(header = if (isTurkish) "Aktif Modüller" else "Active Modules") {
            CupertinoSettingRow(
                title = if (isTurkish) "Tüm modüller ($activeModules/${AuraSettings.TOTAL_MODULES_COUNT})" else "All modules ($activeModules/${AuraSettings.TOTAL_MODULES_COUNT})",
                subtitle = if (isTurkish) "11 modülün tamamını ayrı ayrı açıp kapatın" else "Manage all 11 modules individually",
                valueText = "$activeModules/${AuraSettings.TOTAL_MODULES_COUNT}",
                icon = Icons.Rounded.Widgets,
                iconColor = c.indigo,
                onClick = onOpenAllModules
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "Müzik" else "Media",
                checked = settings.enableMedia,
                onCheckedChange = { on -> onUpdate { it.copy(enableMedia = on) } },
                icon = Icons.Rounded.MusicNote, iconColor = c.pink
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "Şarj" else "Charging",
                checked = settings.enableCharging,
                onCheckedChange = { on -> onUpdate { it.copy(enableCharging = on) } },
                icon = Icons.Rounded.BatteryChargingFull, iconColor = c.green
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "5 Kademeli Fener" else "5-Level Flashlight",
                checked = settings.enableFlashlightModule,
                onCheckedChange = { on -> onUpdate { it.copy(enableFlashlightModule = on) } },
                icon = Icons.Rounded.FlashlightOn, iconColor = c.orange
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "Bildirimler" else "Notifications",
                checked = settings.enableNotifications,
                onCheckedChange = { on -> onUpdate { it.copy(enableNotifications = on) } },
                icon = Icons.Rounded.Notifications, iconColor = c.red
            )
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Yüz Tanıma Animasyonu" else "Face ID Animation",
            footer = if (isTurkish) {
                "Hap: Solda kilit, sağda yeşil tarama halkası (kilit ekranındaki saati kapatmaz) · Büyük kart: Dönen 3D yeşil küre → gülen Face ID."
            } else {
                "Pill: Lock icon + green scan ring (keeps lock clock clear) · Large Card: 3D green wireframe globe → smiling Face ID."
            }
        ) {
            CupertinoSwitchRow(
                title = if (isTurkish) "Yüz Tanıma (Face ID)" else "Face ID Module",
                checked = settings.enableFaceId,
                onCheckedChange = { on -> onUpdate { it.copy(enableFaceId = on) } },
                icon = Icons.Rounded.Face, iconColor = c.teal
            )
            CupertinoDivider(startIndentDp = 16)
            Column(modifier = Modifier.padding(12.dp)) {
                CupertinoSegmentedControl(
                    items = FaceIdDisplayStyle.entries,
                    selectedItem = settings.faceIdDisplayStyle,
                    labelProvider = {
                        when (it) {
                            FaceIdDisplayStyle.PILL -> if (isTurkish) "Hap" else "Pill"
                            FaceIdDisplayStyle.LARGE_CARD -> if (isTurkish) "Büyük kart" else "Large card"
                        }
                    },
                    onItemSelected = { style -> onUpdate { it.copy(faceIdDisplayStyle = style) } }
                )
            }
        }

        CupertinoGroupedSection(header = if (isTurkish) "Müzik" else "Media") {
            CupertinoSwitchRow(
                title = if (isTurkish) "Duraklatınca Adada Kalsın" else "Keep When Paused",
                subtitle = if (isTurkish) "Kapalıysa 15 sn sonra kaybolur, çalınca geri gelir" else "Hides 15s after pause; returns on play",
                checked = settings.keepMediaWhenPaused,
                onCheckedChange = { on -> onUpdate { it.copy(keepMediaWhenPaused = on) } }
            )
            CupertinoDivider(startIndentDp = 14)
            CupertinoSwitchRow(
                title = if (isTurkish) "Dalgalı (Squiggly) İlerleme Çubuğu" else "Squiggly Progress Bar",
                checked = settings.squigglySeekbar,
                onCheckedChange = { on -> onUpdate { it.copy(squigglySeekbar = on) } }
            )
        }

        CupertinoGroupedSection(header = "Dock") {
            CupertinoSwitchRow(
                title = if (isTurkish) "Hızlı Dock Etkin" else "Enable Quick Dock",
                checked = settings.enableDock,
                onCheckedChange = { on -> onUpdate { it.copy(enableDock = on) } },
                icon = Icons.Rounded.Apps, iconColor = c.blue
            )
            CupertinoDivider()
            CupertinoSettingRow(
                title = if (isTurkish) "Dock Kısayolları" else "Dock Shortcuts",
                valueText = "${settings.quickDockApps.size} uyg · ${settings.quickDockTools.size} araç",
                onClick = onOpenDockEditor
            )
            CupertinoDivider(startIndentDp = 14)
            CupertinoSettingRow(
                title = if (isTurkish) "Kronometreyi Adada Başlat" else "Start Stopwatch on Island",
                icon = Icons.Rounded.Timer, iconColor = c.orange, showChevron = false,
                onClick = onStartStopwatch
            )
        }

        CupertinoGroupedSection(header = if (isTurkish) "Şarj" else "Charging") {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(if (isTurkish) "Şarj bilgisini bir süre sonra gizle" else "Auto-hide charging info", color = c.secondaryLabel, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(6.dp))
                CupertinoSegmentedControl(
                    items = listOf(0, 5, 10, 30, 60),
                    selectedItem = settings.chargingAutoHideSeconds,
                    labelProvider = { if (it == 0) (if (isTurkish) "Sürekli" else "Always") else "${it}s" },
                    onItemSelected = { sec -> onUpdate { it.copy(chargingAutoHideSeconds = sec) } }
                )
            }
            CupertinoDivider(startIndentDp = 14)
            CupertinoSwitchRow(
                title = if (isTurkish) "Şarj Detaylarını Göster" else "Show Charging Details",
                subtitle = if (isTurkish) "Canlı Watt, Voltaj ve Sıcaklık (°C)" else "Live Wattage, Voltage & Temperature",
                checked = settings.showChargingDetails,
                onCheckedChange = { on -> onUpdate { it.copy(showChargingDetails = on) } }
            )
            CupertinoDivider(startIndentDp = 14)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    ChargingAnimationStyle.FLUID_WAVE to "Dalga",
                    ChargingAnimationStyle.NEON_RING to "Neon",
                    ChargingAnimationStyle.SPARKLE_PARTICLES to "Parıltı",
                    ChargingAnimationStyle.CLASSIC_IOS_BATTERY to "iOS"
                ).forEach { (style, label) ->
                    val selected = settings.chargingAnimationStyle == style
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) c.green.copy(alpha = 0.14f) else c.secondaryCard.copy(alpha = 0.45f))
                            .border(if (selected) 2.dp else 1.dp, if (selected) c.green else c.separator.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .clickable { onUpdate { it.copy(chargingAnimationStyle = style) } }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        ChargingIndicatorCanvas(78, style, c.green, true, selected, Modifier.size(48.dp, 26.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(label, color = c.label, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        CupertinoGroupedSection(header = if (isTurkish) "Kulaklık & Aramalar" else "Headphones & Calls") {
            CupertinoSettingRow(
                title = if (isTurkish) "Kulaklık Pili İzni" else "Headphone Battery Permission",
                subtitle = if (isTurkish) "Anker, Ugreen, FreeBuds, Galaxy Buds, AirPods, Sony, JBL, Araç" else "Anker, Ugreen, FreeBuds, Galaxy Buds, AirPods, Sony, JBL, Car",
                valueText = if (bluetoothPermissionGranted) (if (isTurkish) "Verildi" else "Granted") else (if (isTurkish) "İzin Ver" else "Grant"),
                icon = Icons.Rounded.Headphones, iconColor = c.teal,
                onClick = onRequestBluetoothPermission
            )
            CupertinoDivider()
            CupertinoSettingRow(
                title = if (isTurkish) "Aramayı Yanıtlama İzni" else "Call Answer Permission",
                subtitle = if (isTurkish) "Samsung Telefon ve WhatsApp aramalarını adadan Aç/Reddet" else "Answer/Decline Samsung Phone & WhatsApp calls",
                icon = Icons.Rounded.Call, iconColor = c.green,
                onClick = onOpenNotificationAccess
            )
        }

        CupertinoGroupedSection(header = if (isTurkish) "Bildirimler" else "Notifications") {
            CupertinoSwitchRow(
                title = if (isTurkish) "Sistem Mesajlarını Göster" else "Show System Messages",
                subtitle = if (isTurkish) "Android Sistemi, ekran görüntüsü kaydedildi, USB bağlantısı vb." else "Android System, screenshot saved, USB alerts, etc.",
                checked = settings.showSystemNotifications,
                onCheckedChange = { on -> onUpdate { it.copy(showSystemNotifications = on) } }
            )
            CupertinoDivider(startIndentDp = 16)
            CupertinoSwitchRow(
                title = if (isTurkish) "Mesajda Kartı Otomatik Aç" else "Auto-Expand on Message",
                checked = settings.autoExpandOnMessage,
                onCheckedChange = { on -> onUpdate { it.copy(autoExpandOnMessage = on) } }
            )
            CupertinoDivider(startIndentDp = 16)
            CupertinoSwitchRow(
                title = if (isTurkish) "Sistem Bildirimini Gizle" else "Suppress System Heads-Up",
                checked = settings.suppressSystemHeadsUp,
                onCheckedChange = { on -> onUpdate { it.copy(suppressSystemHeadsUp = on) } }
            )
            CupertinoDivider(startIndentDp = 16)
            CupertinoSettingRow(
                title = if (isTurkish) "Uygulamalar" else "App Filter",
                valueText = if (settings.excludedNotificationPackages.isEmpty()) (if (isTurkish) "Tümü" else "All")
                else "${settings.excludedNotificationPackages.size} gizli",
                onClick = { showAppFilterDialog = true }
            )
            CupertinoDivider(startIndentDp = 16)
            CupertinoSettingRow(
                title = if (isTurkish) "Çakışmayı Önle (Rehber)" else "Prevent Heads-Up Collision",
                icon = Icons.Rounded.Info, iconColor = c.orange,
                onClick = { showCollisionGuide = true }
            )
        }

        CupertinoGroupedSection(header = if (isTurkish) "Sistem, Dil & Güncelleme" else "System, Language & Updates") {
            Column(modifier = Modifier.padding(12.dp)) {
                CupertinoSegmentedControl(
                    items = AppLanguage.entries,
                    selectedItem = settings.language,
                    labelProvider = {
                        when (it) {
                            AppLanguage.TURKISH -> "Türkçe"
                            AppLanguage.ENGLISH -> "English"
                            AppLanguage.SYSTEM -> if (isTurkish) "Sistem" else "System"
                        }
                    },
                    onItemSelected = { lang -> onUpdate { it.copy(language = lang) } }
                )
            }
            CupertinoDivider(startIndentDp = 16)
            CupertinoSettingRow(
                title = if (isTurkish) "Pil Optimizasyonu (Samsung/Huawei/Xiaomi)" else "OEM Battery Settings",
                icon = Icons.Rounded.BatterySaver, iconColor = c.green,
                onClick = onOpenBatterySettings
            )
            CupertinoDivider()
            CupertinoSettingRow(
                title = if (isTurkish) "Güncellemeleri Kontrol Et" else "Check for Updates",
                subtitle = "GitHub Releases · v$appVersionName",
                icon = Icons.Rounded.SystemUpdate, iconColor = c.blue,
                onClick = onCheckUpdates
            )
        }
    }

    if (showAppFilterDialog) {
        AlertDialog(
            onDismissRequest = { showAppFilterDialog = false },
            title = { Text(if (isTurkish) "Bildirim Uygulama Filtresi" else "Notification App Filter", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                    installedApps.forEach { (pkg, label) ->
                        val allowed = !settings.excludedNotificationPackages.contains(pkg)
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                onUpdate { s ->
                                    val next = if (allowed) s.excludedNotificationPackages + pkg else s.excludedNotificationPackages - pkg
                                    s.copy(excludedNotificationPackages = next)
                                }
                            }.padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label, color = c.label, fontSize = 14.sp, modifier = Modifier.weight(1f))
                            if (allowed) Icon(Icons.Rounded.Check, null, tint = c.green, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAppFilterDialog = false }) { Text(if (isTurkish) "Kapat" else "Close") }
            }
        )
    }

    if (showCollisionGuide) {
        AlertDialog(
            onDismissRequest = { showCollisionGuide = false },
            title = { Text(if (isTurkish) "Çakışmayı Önle" else "Prevent Heads-Up Collisions", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (isTurkish) {
                        "• Samsung (One UI): Ayarlar > Bildirimler > Bildirim açılır penceresi stili > 'Özet' seçin veya AuraIsland > 'Sistem bildirimini gizle' açın.\n\n" +
                            "• Huawei (EMUI / HarmonyOS): Ayarlar > Bildirimler > Uygulama başına 'Afişler' seçeneğini kapatabilirsiniz.\n\n" +
                            "• Samsung Now Bar / Xiaomi HyperIsland: Davranış sekmesinden 'Now Bar / Canlı Çip Çıkınca Gizle' anahtarını açık tutun."
                    } else {
                        "• Samsung (One UI): Set Notification pop-up style to Brief or enable 'Suppress System Heads-Up'.\n\n" +
                            "• Huawei (EMUI / HarmonyOS): Disable Banner pop-ups per app if you only want AuraIsland.\n\n" +
                            "• Now Bar / HyperIsland: Keep 'Hide on Live Chip' enabled in the Behavior tab."
                    },
                    fontSize = 13.sp, lineHeight = 19.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showCollisionGuide = false }) { Text(if (isTurkish) "Tamam" else "OK") }
            }
        )
    }
}
