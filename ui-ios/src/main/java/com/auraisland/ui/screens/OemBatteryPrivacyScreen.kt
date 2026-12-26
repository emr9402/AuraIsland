package com.auraisland.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraisland.core.model.AppLanguage
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.oem.OemHelper
import com.auraisland.ui.components.CupertinoDivider
import com.auraisland.ui.components.CupertinoGroupedSection
import com.auraisland.ui.components.CupertinoScaffold
import com.auraisland.ui.components.CupertinoSegmentedControl
import com.auraisland.ui.components.CupertinoSettingRow
import com.auraisland.ui.components.CupertinoSwitchRow
import com.auraisland.ui.theme.CupertinoTheme

@Composable
fun OemBatteryPrivacyScreen(
    settings: AuraSettings,
    isTurkish: Boolean,
    onUpdate: ((AuraSettings) -> AuraSettings) -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onOpenOverlay: () -> Unit,
    onBack: () -> Unit
) {
    val c = CupertinoTheme.colors
    val oem = OemHelper.detectOem()

    CupertinoScaffold(
        title = if (isTurkish) "Pil, Dil & Gizlilik" else "Battery, Language & Privacy",
        backLabel = if (isTurkish) "Ayarlar" else "Settings",
        onBack = onBack
    ) {
        CupertinoGroupedSection(
            header = if (isTurkish) "Dil (Language)" else "Language"
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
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
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Davranış & Yedek Overlay" else "Behavior & Fallback Overlay"
        ) {
            CupertinoSwitchRow(
                title = if (isTurkish) "Tam Ekran Video/Oyunda Gizle" else "Hide in Fullscreen Video/Games",
                checked = settings.hideInFullscreen,
                onCheckedChange = { on -> onUpdate { it.copy(hideInFullscreen = on) } },
                icon = Icons.Rounded.Fullscreen,
                iconColor = c.indigo
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "Boşta (Idle) İken Gizle" else "Hide When Idle",
                checked = settings.hideWhenIdle,
                onCheckedChange = { on -> onUpdate { it.copy(hideWhenIdle = on) } },
                icon = Icons.Rounded.VisibilityOff,
                iconColor = c.gray
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "Yedek Overlay Modu (SYSTEM_ALERT_WINDOW)" else "Fallback Overlay Mode",
                subtitle = if (isTurkish) "Erişilebilirlik kapalıysa kullanılır" else "Used when Accessibility is disabled",
                checked = settings.useFallbackOverlay,
                onCheckedChange = { on -> onUpdate { it.copy(useFallbackOverlay = on) } },
                icon = Icons.Rounded.Layers,
                iconColor = c.orange
            )
            CupertinoDivider()
            CupertinoSettingRow(
                title = if (isTurkish) "Erişilebilirlik Ayarlarını Aç" else "Open Accessibility Settings",
                icon = Icons.Rounded.Language,
                iconColor = c.blue,
                onClick = onOpenAccessibility
            )
            CupertinoDivider()
            CupertinoSettingRow(
                title = if (isTurkish) "Üstte Gösterme İznini Aç" else "Open Overlay Permission",
                icon = Icons.Rounded.Layers,
                iconColor = c.teal,
                onClick = onOpenOverlay
            )
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Markaya Özel Pil Rehberi (${oem.name})" else "OEM Battery Guide (${oem.name})"
        ) {
            CupertinoSettingRow(
                title = if (isTurkish) "Cihaz Pil Ayarını Aç" else "Open OEM Battery Settings",
                subtitle = if (isTurkish) {
                    "Samsung: Kısıtlanmamış · Huawei: Manuel Yönet · Xiaomi: Otomatik Başlatma"
                } else {
                    "Samsung: Unrestricted · Huawei: Manage Manually · Xiaomi: Autostart"
                },
                icon = Icons.Rounded.BatterySaver,
                iconColor = c.green,
                onClick = onOpenBatterySettings
            )
            CupertinoDivider(startIndentDp = 14)
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = if (isTurkish) {
                        "• Samsung (One UI): Ayarlar > Uygulamalar > AuraIsland > Pil > Kısıtlanmamış.\n" +
                            "• Huawei (EMUI / HarmonyOS): Ayarlar > Pil > Uygulama Başlatma > AuraIsland > Manuel Yönet (Otomatik, İkincil ve Arka Plan açık).\n" +
                            "• Xiaomi (HyperOS / MIUI): Uygulama Bilgisi > Otomatik Başlatma Açık > Pil Tasarrufu: Kısıtlama Yok."
                    } else {
                        "• Samsung (One UI): Settings > Apps > AuraIsland > Battery > Unrestricted.\n" +
                            "• Huawei (EMUI / HarmonyOS): Settings > Battery > App Launch > AuraIsland > Manage Manually (enable all 3).\n" +
                            "• Xiaomi (HyperOS / MIUI): App Info > Autostart ON > Battery Saver: No restrictions."
                    },
                    color = c.secondaryLabel,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Gizlilik Garantisi" else "Privacy Guarantee"
        ) {
            CupertinoSettingRow(
                title = if (isTurkish) "Sıfır İnternet İzni & Sıfır GMS" else "Zero Internet Permission & Zero GMS",
                subtitle = if (isTurkish) {
                    "Uygulama tamamen çevrimdışı çalışır. Bildirimleriniz, profil fotoğraflarınız ve medya verileriniz cihaz dışına asla çıkmaz."
                } else {
                    "Runs 100% offline. Notifications, avatars, and media metadata never leave your device."
                },
                icon = Icons.Rounded.Lock,
                iconColor = c.green,
                showChevron = false
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
    }
}
