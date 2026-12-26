package com.auraisland.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.ChargingAnimationStyle
import com.auraisland.overlay.ui.ChargingIndicatorCanvas
import com.auraisland.overlay.ui.IslandPreviewWidget
import com.auraisland.overlay.ui.PreviewDemoMode
import com.auraisland.ui.components.CupertinoDivider
import com.auraisland.ui.components.CupertinoGroupedSection
import com.auraisland.ui.components.CupertinoScaffold
import com.auraisland.ui.components.CupertinoSettingRow
import com.auraisland.ui.components.CupertinoSwitchRow
import com.auraisland.ui.theme.CupertinoTheme

@Composable
fun LiveActivitiesScreen(
    settings: AuraSettings,
    isTurkish: Boolean,
    onUpdate: ((AuraSettings) -> AuraSettings) -> Unit,
    onStartStopwatch: () -> Unit,
    onStartQuickTimer: (Long) -> Unit,
    onBack: () -> Unit
) {
    val c = CupertinoTheme.colors

    CupertinoScaffold(
        title = if (isTurkish) "Canlı Aktiviteler" else "Live Activities",
        backLabel = if (isTurkish) "Ayarlar" else "Settings",
        onBack = onBack
    ) {
        IslandPreviewWidget(
            settings = settings,
            isTurkish = isTurkish,
            initialDemo = PreviewDemoMode.CHARGING,
            modifier = Modifier.padding(bottom = 18.dp)
        )

        CupertinoGroupedSection(
            header = if (isTurkish) "Şarj & Pil" else "Charging & Battery"
        ) {
            CupertinoSwitchRow(
                title = if (isTurkish) "Şarj ve Düşük Pil Göstergesi" else "Charging & Low Battery Indicator",
                subtitle = if (isTurkish) "Hızlı şarj, watt bilgisi ve %20/%10 uyarıları" else "Fast charge, wattage & 20%/10% alerts",
                checked = settings.enableCharging,
                onCheckedChange = { on -> onUpdate { it.copy(enableCharging = on) } },
                icon = Icons.Rounded.BatteryChargingFull,
                iconColor = c.green
            )
            CupertinoDivider(startIndentDp = 14)
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    if (isTurkish) "Şarj Dolum Animasyonu" else "Charging Animation Style",
                    color = c.secondaryLabel,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val styles = listOf(
                        ChargingAnimationStyle.FLUID_WAVE to (if (isTurkish) "Dalga" else "Wave"),
                        ChargingAnimationStyle.NEON_RING to (if (isTurkish) "Neon Halka" else "Neon Ring"),
                        ChargingAnimationStyle.SPARKLE_PARTICLES to (if (isTurkish) "Parıltı" else "Sparkle"),
                        ChargingAnimationStyle.CLASSIC_IOS_BATTERY to (if (isTurkish) "Klasik iOS" else "iOS Classic")
                    )
                    styles.forEach { (style, label) ->
                        val selected = settings.chargingAnimationStyle == style
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) c.green.copy(alpha = 0.14f) else c.secondaryCard.copy(alpha = 0.45f))
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) c.green else c.separator.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onUpdate { it.copy(chargingAnimationStyle = style) } }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            ChargingIndicatorCanvas(
                                level = 76,
                                style = style,
                                accentColor = c.green,
                                isCharging = true,
                                isAnimating = selected,
                                modifier = Modifier.size(width = 52.dp, height = 28.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(label, color = c.label, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Medya & Bildirimler" else "Media & Notifications"
        ) {
            CupertinoSwitchRow(
                title = if (isTurkish) "Arka Plan Medya Kontrolleri" else "Background Media Controls",
                subtitle = if (isTurkish) "Spotify, YouTube Music, Apple Music & tarayıcı" else "Spotify, YouTube Music, Apple Music & browsers",
                checked = settings.enableMedia,
                onCheckedChange = { on -> onUpdate { it.copy(enableMedia = on) } },
                icon = Icons.Rounded.MusicNote,
                iconColor = c.pink
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "Tüm Uygulama Bildirimleri" else "All App Notifications",
                subtitle = if (isTurkish) "Dinamik uygulama rengi ve spot ışığıyla" else "With dynamic app color & ambient glow",
                checked = settings.enableNotifications,
                onCheckedChange = { on -> onUpdate { it.copy(enableNotifications = on) } },
                icon = Icons.Rounded.Notifications,
                iconColor = c.red
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "Kişi ve Grup Profil Fotoğrafları" else "Sender & Group Profile Photos",
                subtitle = if (isTurkish) "WhatsApp, Telegram, Instagram & SMS (128px LruCache)" else "WhatsApp, Telegram, Instagram & SMS (128px LruCache)",
                checked = settings.showAvatars,
                onCheckedChange = { on -> onUpdate { it.copy(showAvatars = on) } },
                icon = Icons.Rounded.Person,
                iconColor = c.blue
            )
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Sistem & Araçlar" else "System & Tools"
        ) {
            CupertinoSwitchRow(
                title = if (isTurkish) "Gelen & Aktif Aramalar" else "Incoming & Active Calls",
                checked = settings.enableCalls,
                onCheckedChange = { on -> onUpdate { it.copy(enableCalls = on) } },
                icon = Icons.Rounded.Call,
                iconColor = c.green
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "Bluetooth Kulaklık & Cihazlar" else "Bluetooth Headphones & Devices",
                checked = settings.enableBluetooth,
                onCheckedChange = { on -> onUpdate { it.copy(enableBluetooth = on) } },
                icon = Icons.Rounded.Bluetooth,
                iconColor = c.blue
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "Sessiz / Titreşim / Zil Modu" else "Silent / Vibrate / Ring Mode",
                checked = settings.enableRinger,
                onCheckedChange = { on -> onUpdate { it.copy(enableRinger = on) } },
                icon = Icons.Rounded.VolumeOff,
                iconColor = c.orange
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "Kronometre & Zamanlayıcı" else "Stopwatch & Timer",
                checked = settings.enableStopwatchTimer,
                onCheckedChange = { on -> onUpdate { it.copy(enableStopwatchTimer = on) } },
                icon = Icons.Rounded.Timer,
                iconColor = c.orange
            )
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Hızlı Test Başlatıcı" else "Quick Live Test"
        ) {
            CupertinoSettingRow(
                title = if (isTurkish) "Kronometreyi Adada Başlat" else "Start Stopwatch on Island",
                icon = Icons.Rounded.PlayArrow,
                iconColor = c.orange,
                showChevron = false,
                onClick = onStartStopwatch
            )
            CupertinoDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(1L to "1 dk", 5L to "5 dk", 15L to "15 dk").forEach { (mins, label) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(c.orange.copy(alpha = 0.16f))
                            .clickable { onStartQuickTimer(mins * 60_000L) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(label, color = c.orange, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
