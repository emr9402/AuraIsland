package com.auraisland.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.auraisland.core.model.AppLanguage
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.CardThemeStyle
import com.auraisland.core.model.CustomDesignConfig
import com.auraisland.core.prefs.SettingsRepository
import com.auraisland.core.update.UpdateInfo
import com.auraisland.overlay.ui.PreviewDemoMode
import com.auraisland.presets.DevicePresetRepository
import com.auraisland.ui.screens.AppearanceTabScreen
import com.auraisland.ui.screens.BatteryRecommendationsScreen
import com.auraisland.ui.screens.BehaviorTabScreen
import com.auraisland.ui.screens.CustomDesignStudioScreen
import com.auraisland.ui.screens.GesturesQuickDockScreen
import com.auraisland.ui.screens.IslandTabScreen
import com.auraisland.ui.screens.ModulesTabScreen
import com.auraisland.ui.screens.OnboardingWizardScreen
import com.auraisland.ui.screens.PermissionStatus
import com.auraisland.ui.screens.PositionTabScreen
import com.auraisland.ui.theme.AuraCupertinoTheme
import com.auraisland.ui.theme.CupertinoTheme
import java.util.Locale

private object Routes {
    const val ONBOARDING = "onboarding"
    const val TABS = "tabs"
    const val STUDIO = "studio"
    const val DOCK_EDITOR = "dock_editor"
    const val BATTERY_ADVISOR = "battery_advisor"
}

private data class SearchEntry(val title: String, val keywords: String, val targetTab: Int)

@Composable
fun AuraIslandSettingsApp(
    settingsRepository: SettingsRepository,
    presetRepository: DevicePresetRepository,
    permissions: PermissionStatus,
    appVersionName: String = "2.2.0",
    bluetoothPermissionGranted: Boolean = false,
    updateInfo: UpdateInfo? = null,
    updateDownloadProgress: Float? = null,
    onDownloadUpdate: () -> Unit = {},
    onCheckUpdates: () -> Unit = {},
    onRequestBluetoothPermission: () -> Unit = {},
    onOpenAccessibility: () -> Unit,
    onOpenOverlay: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onAutoDetectCutout: () -> Unit,
    onStartStopwatch: () -> Unit,
    onStartQuickTimer: (Long) -> Unit = {},
    onTriggerDemoOnIsland: (PreviewDemoMode) -> Unit = {},
    onShowAllPreview: () -> Unit = {},
    onClearIsland: () -> Unit = {},
    onTestStudioOnIsland: (CustomDesignConfig) -> Unit = {},
    onTestAnimation: () -> Unit = {},
    onLanguageChanged: (AppLanguage) -> Unit
) {
    val settings by settingsRepository.settings.collectAsState()
    val isTurkish = when (settings.language) {
        AppLanguage.TURKISH -> true
        AppLanguage.ENGLISH -> false
        AppLanguage.SYSTEM -> Locale.getDefault().language.startsWith("tr", ignoreCase = true)
    }

    val navController = rememberNavController()
    val startDestination = if (settings.onboardingCompleted) Routes.TABS else Routes.ONBOARDING
    var selectedTab by remember { mutableIntStateOf(0) }
    var showSearch by remember { mutableStateOf(false) }

    val updateSettings: ((AuraSettings) -> AuraSettings) -> Unit = { transform ->
        val oldLang = settings.language
        settingsRepository.update(transform)
        val newLang = settingsRepository.settings.value.language
        if (newLang != oldLang) onLanguageChanged(newLang)
    }

    AuraCupertinoTheme {
        val c = CupertinoTheme.colors
        NavHost(navController = navController, startDestination = startDestination) {
            composable(Routes.ONBOARDING) {
                OnboardingWizardScreen(
                    permissions = permissions,
                    isTurkish = isTurkish,
                    onOpenAccessibility = onOpenAccessibility,
                    onOpenOverlay = onOpenOverlay,
                    onOpenNotificationAccess = onOpenNotificationAccess,
                    onOpenBatterySettings = onOpenBatterySettings,
                    onFinish = {
                        settingsRepository.update { it.copy(onboardingCompleted = true) }
                        navController.navigate(Routes.TABS) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
                    }
                )
            }
            composable(Routes.TABS) {
                Box(modifier = Modifier.fillMaxSize()) {
                    when (selectedTab) {
                        0 -> IslandTabScreen(
                            settings = settings,
                            permissions = permissions,
                            appVersionName = appVersionName,
                            isTurkish = isTurkish,
                            updateInfo = updateInfo,
                            updateDownloadProgress = updateDownloadProgress,
                            onDownloadUpdate = onDownloadUpdate,
                            onOpenSearch = { showSearch = true },
                            onUpdate = updateSettings,
                            onNavigateWizard = { navController.navigate(Routes.ONBOARDING) },
                            onOpenBatteryAdvisor = { navController.navigate(Routes.BATTERY_ADVISOR) },
                            onTriggerDemoOnIsland = onTriggerDemoOnIsland,
                            onShowAllPreview = onShowAllPreview,
                            onClearIsland = onClearIsland
                        )
                        1 -> PositionTabScreen(
                            settings = settings,
                            presetRepository = presetRepository,
                            isTurkish = isTurkish,
                            onOpenSearch = { showSearch = true },
                            onUpdate = updateSettings,
                            onAutoDetectCutout = onAutoDetectCutout
                        )
                        2 -> AppearanceTabScreen(
                            settings = settings,
                            isTurkish = isTurkish,
                            onOpenSearch = { showSearch = true },
                            onOpenStudio = { navController.navigate(Routes.STUDIO) },
                            onUpdate = updateSettings
                        )
                        3 -> BehaviorTabScreen(
                            settings = settings,
                            isTurkish = isTurkish,
                            onOpenSearch = { showSearch = true },
                            onUpdate = updateSettings,
                            onTestAnimation = onTestAnimation
                        )
                        else -> ModulesTabScreen(
                            settings = settings,
                            appVersionName = appVersionName,
                            isTurkish = isTurkish,
                            bluetoothPermissionGranted = bluetoothPermissionGranted,
                            onOpenSearch = { showSearch = true },
                            onUpdate = updateSettings,
                            onRequestBluetoothPermission = onRequestBluetoothPermission,
                            onOpenNotificationAccess = onOpenNotificationAccess,
                            onOpenBatterySettings = onOpenBatterySettings,
                            onCheckUpdates = onCheckUpdates,
                            onOpenDockEditor = { navController.navigate(Routes.DOCK_EDITOR) },
                            onStartStopwatch = onStartStopwatch
                        )
                    }

                    // Frosted 5-Tab iOS Bottom Bar
                    IosBottomTabBar(
                        selectedTab = selectedTab,
                        isTurkish = isTurkish,
                        onSelectTab = { selectedTab = it },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
            composable(Routes.STUDIO) {
                CustomDesignStudioScreen(
                    settings = settings,
                    isTurkish = isTurkish,
                    onSave = { cfg ->
                        updateSettings { it.copy(cardTheme = CardThemeStyle.CUSTOM_STUDIO, customDesign = cfg) }
                    },
                    onTestOnIsland = onTestStudioOnIsland,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.DOCK_EDITOR) {
                GesturesQuickDockScreen(
                    settings = settings,
                    isTurkish = isTurkish,
                    onUpdate = updateSettings,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.BATTERY_ADVISOR) {
                BatteryRecommendationsScreen(
                    settings = settings,
                    isTurkish = isTurkish,
                    onUpdate = updateSettings,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        if (showSearch) {
            SettingsSearchDialog(
                isTurkish = isTurkish,
                onDismiss = { showSearch = false },
                onSelectTab = { tab ->
                    selectedTab = tab
                    showSearch = false
                },
                onOpenStudio = {
                    showSearch = false
                    navController.navigate(Routes.STUDIO)
                },
                onOpenBatteryAdvisor = {
                    showSearch = false
                    navController.navigate(Routes.BATTERY_ADVISOR)
                }
            )
        }
    }
}

@Composable
private fun IosBottomTabBar(
    selectedTab: Int,
    isTurkish: Boolean,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = CupertinoTheme.colors
    val tabs = listOf(
        Triple(0, Icons.Rounded.AutoAwesome, if (isTurkish) "Ada" else "Island"),
        Triple(1, Icons.Rounded.CenterFocusStrong, if (isTurkish) "Konum" else "Position"),
        Triple(2, Icons.Rounded.Palette, if (isTurkish) "Görünüm" else "Style"),
        Triple(3, Icons.Rounded.Tune, if (isTurkish) "Davranış" else "Behavior"),
        Triple(4, Icons.Rounded.Widgets, if (isTurkish) "Modüller" else "Modules")
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(c.card.copy(alpha = 0.94f))
            .navigationBarsPadding()
    ) {
        HorizontalDivider(thickness = 0.5.dp, color = c.separator.copy(alpha = 0.6f))
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { (idx, icon, label) ->
                val selected = idx == selectedTab
                val tint = if (selected) c.blue else c.tertiaryLabel
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectTab(idx) }
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(label, color = tint, fontSize = 10.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }
    }
}

@Composable
private fun SettingsSearchDialog(
    isTurkish: Boolean,
    onDismiss: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onOpenStudio: () -> Unit,
    onOpenBatteryAdvisor: () -> Unit
) {
    val c = CupertinoTheme.colors
    var query by remember { mutableStateOf("") }
    val entries = remember(isTurkish) {
        listOf(
            SearchEntry(if (isTurkish) "Pil Önerileri (OLED Eco Modu)" else "Battery Tips (OLED Eco)", "pil battery oled eco öneri tasarruf", -2),
            SearchEntry(if (isTurkish) "Boşta Görünüm (Hap / Gizli / Kapalı)" else "Idle Display Mode", "idle boşta hap gizli kapalı", 0),
            SearchEntry(if (isTurkish) "Önizle Izgarası (15 Modül)" else "Preview Grid (15 Modules)", "önizle müzik dock fener şarj yüz tanıma skor", 0),
            SearchEntry(if (isTurkish) "Çentiğin Altında / Çentik Üzerinde" else "Below Notch / Over Notch", "çentik notch alt üst a17 5g kamera kaçınma", 1),
            SearchEntry(if (isTurkish) "Kompakt Genişlik (68–150 dp)" else "Compact Pill Width", "genişlik kompakt dar boyut ikon wifi", 1),
            SearchEntry(if (isTurkish) "P40 Sol Kenar / Hizalama Modu" else "P40 Left Edge Anchor Mode", "p40 sol sağ merkez hizalama kamera", 1),
            SearchEntry(if (isTurkish) "Cihaz Profilleri (A17 5G, A36 5G, P40)" else "Device Presets", "samsung a17 a36 huawei p40 s25 s26 pixel xiaomi", 1),
            SearchEntry(if (isTurkish) "Sıvı Damla (Droplet) Açılma Animasyonu" else "Liquid Droplet Animation", "damla droplet düzen sıvı animasyon", 2),
            SearchEntry(if (isTurkish) "Animatif Temalar (Fluid Glass, Aurora...)" else "Animated Themes", "fluid glass aurora nabız kuyruklu yıldız prizma kıvılcım", 2),
            SearchEntry(if (isTurkish) "Kart İçi Tema (Deonit Design, Kristal)" else "Card Themes", "deonit kristal obsidyen siyah", 2),
            SearchEntry(if (isTurkish) "Kendi Tasarımını Yap (Stüdyo)" else "Custom Design Studio", "özel stüdyo ışıma albüm opaklık", -1),
            SearchEntry(if (isTurkish) "Animasyon Hızı & Esneklik" else "Animation Speed & Flexibility", "sakin normal hızlı esnek titreşim", 3),
            SearchEntry(if (isTurkish) "Now Bar / Bildirim Paneli Gizleme" else "Now Bar / Shade Hiding", "now bar hyperisland bildirim paneli kilit ekranı", 3),
            SearchEntry(if (isTurkish) "Yüz Tanıma (Face ID) Modülü" else "Face ID Card Toggle", "yüz tanıma face id kilit", 4),
            SearchEntry(if (isTurkish) "Sistem Mesajlarını Göster" else "Show System Messages", "sistem mesaj ekran görüntüsü android systemui", 4),
            SearchEntry(if (isTurkish) "Kulaklık Pili & Şarj Detayları" else "Headphones & Charging", "anker soundcore ugreen freebuds galaxy buds şarj watt", 4)
        )
    }
    val filtered = entries.filter {
        query.isBlank() || it.title.lowercase().contains(query.lowercase()) || it.keywords.contains(query.lowercase())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isTurkish) "Ayarlarda Ara" else "Search Settings", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    placeholder = { Text(if (isTurkish) "Damla, pil, çentik, P40..." else "Droplet, battery, notch...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                filtered.take(8).forEach { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                when (entry.targetTab) {
                                    -1 -> onOpenStudio()
                                    -2 -> onOpenBatteryAdvisor()
                                    else -> onSelectTab(entry.targetTab)
                                }
                            }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(entry.title, color = c.label, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(if (isTurkish) "Kapat" else "Close") }
        }
    )
}
