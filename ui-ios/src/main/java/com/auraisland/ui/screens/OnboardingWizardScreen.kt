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
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraisland.core.oem.OemHelper
import com.auraisland.core.oem.OemType
import com.auraisland.ui.components.CupertinoGroupedSection
import com.auraisland.ui.components.CupertinoIconBadge
import com.auraisland.ui.components.CupertinoScaffold
import com.auraisland.ui.theme.CupertinoTheme

data class PermissionStatus(
    val accessibilityEnabled: Boolean = false,
    val overlayPermissionGranted: Boolean = false,
    val notificationListenerEnabled: Boolean = false,
    val batteryOptimizationIgnored: Boolean = false
)

@Composable
fun OnboardingWizardScreen(
    permissions: PermissionStatus,
    isTurkish: Boolean,
    onOpenAccessibility: () -> Unit,
    onOpenOverlay: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onFinish: () -> Unit
) {
    val c = CupertinoTheme.colors
    val oem = OemHelper.detectOem()
    val oemHint = when (oem) {
        OemType.SAMSUNG -> if (isTurkish) {
            "Samsung: Pil → Kısıtlanmamış seçeneğini açın."
        } else {
            "Samsung: Set Battery usage to Unrestricted."
        }
        OemType.HUAWEI, OemType.HONOR -> if (isTurkish) {
            "Huawei/Honor: Uygulama Başlatma → Manuel Yönet (3 seçeneği de açık bırakın)."
        } else {
            "Huawei/Honor: App Launch → Manage Manually (enable all 3 toggles)."
        }
        OemType.XIAOMI -> if (isTurkish) {
            "Xiaomi/Redmi: Otomatik Başlatma iznini açın ve pil tasarrufunu kaldırın."
        } else {
            "Xiaomi/Redmi: Enable Autostart and disable battery restrictions."
        }
        else -> if (isTurkish) {
            "Sistemin adayı kapatmaması için pil optimizasyonunu kapatın."
        } else {
            "Disable battery optimization so the system keeps the island alive."
        }
    }

    CupertinoScaffold(
        title = if (isTurkish) "AuraIsland Kurulumu" else "AuraIsland Setup",
        subtitle = if (isTurkish) {
            "Dinamik Ada'nın sorunsuz çalışması için 3 kısa izni tamamlayın. Verileriniz asla cihaz dışına çıkmaz."
        } else {
            "Complete 3 quick permissions so Dynamic Island works smoothly. Your data never leaves your device."
        }
    ) {
        CupertinoGroupedSection(
            header = if (isTurkish) "Adımlar" else "Setup Steps"
        ) {
            WizardStepRow(
                stepNumber = 1,
                title = if (isTurkish) "Erişilebilirlik & Overlay" else "Accessibility & Overlay",
                subtitle = if (isTurkish) {
                    "Durum çubuğuna oturma, jestler ve tam ekran gizleme için önerilir."
                } else {
                    "Recommended for status-bar overlay, gestures & fullscreen hide."
                },
                icon = Icons.Rounded.AccessibilityNew,
                iconColor = c.blue,
                done = permissions.accessibilityEnabled || permissions.overlayPermissionGranted,
                buttonText = if (isTurkish) "İzni Aç" else "Open",
                onClick = onOpenAccessibility
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .padding(bottom = 10.dp)
            ) {
                Text(
                    text = if (isTurkish) "Alternatif: Yedek Overlay İzni (SYSTEM_ALERT_WINDOW)" else "Alternative: Fallback Overlay Permission",
                    color = c.blue,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenOverlay() }
                        .padding(vertical = 4.dp)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .background(c.separator.copy(alpha = 0.5f))
            )
            WizardStepRow(
                stepNumber = 2,
                title = if (isTurkish) "Bildirim Erişimi" else "Notification Access",
                subtitle = if (isTurkish) {
                    "Bildirimleri, profil fotoğraflarını ve medya kontrollerini göstermek için."
                } else {
                    "Required for notifications, sender avatars & media controls."
                },
                icon = Icons.Rounded.NotificationsActive,
                iconColor = c.red,
                done = permissions.notificationListenerEnabled,
                buttonText = if (isTurkish) "İzni Aç" else "Open",
                onClick = onOpenNotificationAccess
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .background(c.separator.copy(alpha = 0.5f))
            )
            WizardStepRow(
                stepNumber = 3,
                title = if (isTurkish) "Pil Optimizasyonu (${oem.name})" else "Battery Optimization (${oem.name})",
                subtitle = oemHint,
                icon = Icons.Rounded.BatterySaver,
                iconColor = c.green,
                done = permissions.batteryOptimizationIgnored,
                buttonText = if (isTurkish) "Ayarla" else "Configure",
                onClick = onOpenBatterySettings
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(c.blue)
                .clickable { onFinish() }
                .padding(vertical = 15.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isTurkish) "Ayarlara Geç" else "Continue to Settings",
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (isTurkish) {
                "Sıfır İnternet İzni · Sıfır Google Play Servisi · %100 Çevrimdışı Gizlilik"
            } else {
                "Zero Internet Permission · Zero GMS · 100% Offline Privacy"
            },
            color = c.secondaryLabel,
            fontSize = 12.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun WizardStepRow(
    stepNumber: Int,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    done: Boolean,
    buttonText: String,
    onClick: () -> Unit
) {
    val c = CupertinoTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CupertinoIconBadge(icon = icon, backgroundColor = iconColor, sizeDp = 36)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .background(if (done) c.green else c.secondaryCard, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$stepNumber",
                        color = if (done) Color.White else c.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(title, color = c.label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(subtitle, color = c.secondaryLabel, fontSize = 12.sp, lineHeight = 16.sp)
        }
        Spacer(modifier = Modifier.width(8.dp))
        if (done) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Done",
                tint = c.green,
                modifier = Modifier.size(26.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.blue.copy(alpha = 0.14f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(buttonText, color = c.blue, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
