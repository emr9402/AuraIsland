package com.auraisland.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VerifiedUser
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
import com.auraisland.overlay.ui.IslandPreviewWidget
import com.auraisland.ui.components.CupertinoDivider
import com.auraisland.ui.components.CupertinoGroupedSection
import com.auraisland.ui.components.CupertinoScaffold
import com.auraisland.ui.components.CupertinoSettingRow
import com.auraisland.ui.components.CupertinoSwitchRow
import com.auraisland.ui.theme.CupertinoTheme

@Composable
fun MainSettingsScreen(
    settings: AuraSettings,
    permissions: PermissionStatus,
    isTurkish: Boolean,
    onToggleEnabled: (Boolean) -> Unit,
    onNavigateAppearance: () -> Unit,
    onNavigatePosition: () -> Unit,
    onNavigateActivities: () -> Unit,
    onNavigateGestures: () -> Unit,
    onNavigateOemBattery: () -> Unit,
    onNavigateWizard: () -> Unit
) {
    val c = CupertinoTheme.colors
    val overlayReady = permissions.accessibilityEnabled || permissions.overlayPermissionGranted
    val allReady = overlayReady && permissions.notificationListenerEnabled

    CupertinoScaffold(
        title = "AuraIsland",
        subtitle = if (isTurkish) "Ayarlar · Dinamik Ada Kontrol Merkezi" else "Settings · Dynamic Island Control Center"
    ) {
        // Pinned Interactive Live Preview
        IslandPreviewWidget(
            settings = settings,
            isTurkish = isTurkish,
            modifier = Modifier.padding(bottom = 14.dp)
        )

        // Status pill row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (allReady) c.green.copy(alpha = 0.14f) else c.orange.copy(alpha = 0.14f))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .background(if (allReady) c.green else c.orange, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when {
                    allReady && settings.enabled -> if (isTurkish) "Dinamik Ada aktif ve hazır" else "Dynamic Island is active and ready"
                    !settings.enabled -> if (isTurkish) "Dinamik Ada şu an kapalı" else "Dynamic Island is currently disabled"
                    else -> if (isTurkish) "Eksik izinler var — Kurulum Sihirbazını açın" else "Permissions needed — open Setup Wizard"
                },
                color = if (allReady && settings.enabled) c.green else c.orange,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Master Controls
        CupertinoGroupedSection(
            header = if (isTurkish) "Genel" else "General"
        ) {
            CupertinoSwitchRow(
                title = if (isTurkish) "Dinamik Ada'yı Etkinleştir" else "Enable Dynamic Island",
                checked = settings.enabled,
                onCheckedChange = onToggleEnabled,
                icon = Icons.Rounded.AutoAwesome,
                iconColor = c.green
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

        // Customization Sections
        CupertinoGroupedSection(
            header = if (isTurkish) "Özelleştirme" else "Customization"
        ) {
            CupertinoSettingRow(
                title = if (isTurkish) "Görünüm, Cam & Spot Işığı" else "Appearance, Glass & Glow",
                subtitle = if (isTurkish) "OLED, Buğlu Cam, Şeffaf, Renkli, Kenarlık & Animasyon" else "OLED, Frosted, Clear, Tinted, Border & Spring",
                icon = Icons.Rounded.Palette,
                iconColor = c.indigo,
                onClick = onNavigateAppearance
            )
            CupertinoDivider()
            CupertinoSettingRow(
                title = if (isTurkish) "Konum & Cihaz Profilleri" else "Position & Device Presets",
                subtitle = if (isTurkish) "DisplayCutout, Samsung, Huawei, Xiaomi & ince ayar" else "DisplayCutout, Samsung, Huawei, Xiaomi & fine-tune",
                icon = Icons.Rounded.CenterFocusStrong,
                iconColor = c.blue,
                onClick = onNavigatePosition
            )
            CupertinoDivider()
            CupertinoSettingRow(
                title = if (isTurkish) "Canlı Aktiviteler & Bildirimler" else "Live Activities & Notifications",
                subtitle = if (isTurkish) "Şarj animasyonları, medya, PP, arama, kronometre" else "Charging styles, media, avatars, calls, timer",
                icon = Icons.Rounded.NotificationsActive,
                iconColor = c.red,
                onClick = onNavigateActivities
            )
            CupertinoDivider()
            CupertinoSettingRow(
                title = if (isTurkish) "Jestler & Hızlı Dock" else "Gestures & Quick Dock",
                subtitle = if (isTurkish) "Çift dokunma, basılı tutma, kaydırma ve araçlar" else "Double tap, long press, swipe & pinned apps",
                icon = Icons.Rounded.TouchApp,
                iconColor = c.orange,
                onClick = onNavigateGestures
            )
        }

        // System & Privacy
        CupertinoGroupedSection(
            header = if (isTurkish) "Sistem & Gizlilik" else "System & Privacy",
            footer = if (isTurkish) {
                "AuraIsland v1.0.0 · %100 Açık Kaynak (MIT) · İnternet izni ve Google Play Servisi içermez."
            } else {
                "AuraIsland v1.0.0 · 100% Open Source (MIT) · Zero internet permission & zero GMS."
            }
        ) {
            CupertinoSettingRow(
                title = if (isTurkish) "Pil Ayarları, Dil & Gizlilik" else "Battery, Language & Privacy",
                subtitle = if (isTurkish) "Samsung / Huawei / Xiaomi rehberi ve dil seçimi" else "Samsung / Huawei / Xiaomi guide & language",
                icon = Icons.Rounded.BatterySaver,
                iconColor = c.teal,
                onClick = onNavigateOemBattery
            )
        }
    }
}
