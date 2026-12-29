package com.auraisland.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import com.auraisland.core.model.AuraSettings
import com.auraisland.ui.components.CupertinoDivider
import com.auraisland.ui.components.CupertinoGroupedSection
import com.auraisland.ui.components.CupertinoScaffold
import com.auraisland.ui.components.CupertinoSwitchRow
import com.auraisland.ui.theme.CupertinoTheme

@Composable
fun AllModulesScreen(
    settings: AuraSettings,
    isTurkish: Boolean,
    onUpdate: ((AuraSettings) -> AuraSettings) -> Unit,
    onBack: () -> Unit
) {
    val c = CupertinoTheme.colors
    val activeCount = settings.activeModulesCount()
    val totalCount = AuraSettings.TOTAL_MODULES_COUNT

    CupertinoScaffold(
        title = if (isTurkish) "Tüm Modüller ($activeCount/$totalCount)" else "All Modules ($activeCount/$totalCount)",
        subtitle = if (isTurkish) "Adada çalışacak her modülü ayrı ayrı yönetin" else "Toggle each live activity module independently",
        trailingAction = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = c.blue)
            }
        }
    ) {
        CupertinoGroupedSection(header = if (isTurkish) "Ana Anahtar" else "Master Switch") {
            CupertinoSwitchRow(
                title = if (isTurkish) "Tüm Modüller" else "All Modules",
                subtitle = if (isTurkish) "$activeCount / $totalCount modül etkin" else "$activeCount / $totalCount modules enabled",
                checked = settings.enableAllModules && activeCount == totalCount,
                onCheckedChange = { on ->
                    onUpdate {
                        it.copy(
                            enableAllModules = on,
                            enableMedia = on,
                            enableCharging = on,
                            enableFlashlightModule = on,
                            enableFaceId = on,
                            enableNotifications = on,
                            enableDock = on,
                            enableBluetooth = on,
                            enableCalls = on,
                            enableStopwatchTimer = on,
                            enableRecording = on,
                            enableNavigation = on
                        )
                    }
                },
                icon = Icons.Rounded.Widgets,
                iconColor = c.indigo
            )
        }

        CupertinoGroupedSection(header = if (isTurkish) "11 Canlı Ada Modülü" else "11 Live Island Modules") {
            CupertinoSwitchRow(
                title = if (isTurkish) "1. Müzik & Medya" else "1. Media Player",
                checked = settings.enableMedia,
                onCheckedChange = { on -> onUpdate { it.copy(enableMedia = on, enableAllModules = true) } },
                icon = Icons.Rounded.MusicNote, iconColor = c.pink
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "2. Şarj & Pil Telemetrisi" else "2. Charging & Telemetry",
                checked = settings.enableCharging,
                onCheckedChange = { on -> onUpdate { it.copy(enableCharging = on, enableAllModules = true) } },
                icon = Icons.Rounded.BatteryChargingFull, iconColor = c.green
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "3. 5 Kademeli El Feneri" else "3. 5-Level Flashlight",
                checked = settings.enableFlashlightModule,
                onCheckedChange = { on -> onUpdate { it.copy(enableFlashlightModule = on, enableAllModules = true) } },
                icon = Icons.Rounded.FlashlightOn, iconColor = c.orange
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "4. Yüz Tanıma (Face ID)" else "4. Face ID",
                checked = settings.enableFaceId,
                onCheckedChange = { on -> onUpdate { it.copy(enableFaceId = on, enableAllModules = true) } },
                icon = Icons.Rounded.Face, iconColor = c.teal
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "5. Bildirimler & Mesajlar" else "5. Notifications",
                checked = settings.enableNotifications,
                onCheckedChange = { on -> onUpdate { it.copy(enableNotifications = on, enableAllModules = true) } },
                icon = Icons.Rounded.Notifications, iconColor = c.red
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "6. Hızlı Dock" else "6. Quick Dock",
                checked = settings.enableDock,
                onCheckedChange = { on -> onUpdate { it.copy(enableDock = on, enableAllModules = true) } },
                icon = Icons.Rounded.Apps, iconColor = c.blue
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "7. Kulaklık & Bluetooth" else "7. Headphones & Bluetooth",
                checked = settings.enableBluetooth,
                onCheckedChange = { on -> onUpdate { it.copy(enableBluetooth = on, enableAllModules = true) } },
                icon = Icons.Rounded.Headphones, iconColor = c.teal
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "8. Aramalar (Telefon & WhatsApp)" else "8. Calls (Phone & WhatsApp)",
                checked = settings.enableCalls,
                onCheckedChange = { on -> onUpdate { it.copy(enableCalls = on, enableAllModules = true) } },
                icon = Icons.Rounded.Call, iconColor = c.green
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "9. Kronometre & Zamanlayıcı" else "9. Stopwatch & Timer",
                checked = settings.enableStopwatchTimer,
                onCheckedChange = { on -> onUpdate { it.copy(enableStopwatchTimer = on, enableAllModules = true) } },
                icon = Icons.Rounded.Timer, iconColor = c.orange
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "10. Ekran / Ses Kaydı" else "10. Screen / Audio Recording",
                checked = settings.enableRecording,
                onCheckedChange = { on -> onUpdate { it.copy(enableRecording = on, enableAllModules = true) } },
                icon = Icons.Rounded.Mic, iconColor = c.red
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "11. Navigasyon & Canlı Skor" else "11. Navigation & Live Score",
                checked = settings.enableNavigation,
                onCheckedChange = { on -> onUpdate { it.copy(enableNavigation = on, enableAllModules = true) } },
                icon = Icons.Rounded.Navigation, iconColor = c.blue
            )
        }
    }
}
