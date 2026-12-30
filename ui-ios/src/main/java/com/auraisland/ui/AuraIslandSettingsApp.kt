package com.auraisland.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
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
import com.auraisland.ui.components.AuraSplashOverlay
import com.auraisland.ui.screens.AllModulesScreen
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
    const val ALL_MODULES = "all_modules"
}

private data class SearchEntry(val title: String, val keywords: String, val targetTab: Int)

@Composable
fun AuraIslandSettingsApp(
    settingsRepository: SettingsRepository,
    presetRepository: DevicePresetRepository,
    permissions: PermissionStatus,
    appVersionName: String = "3.2.0",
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
    onPreviewLayout: () -> Unit = {},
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
    var showSplash by remember { mutableStateOf(true) }

    val updateSettings: ((AuraSettings) -> AuraSettings) -> Unit = { transform ->
        val oldLang = settings.language
        settingsRepository.update(transform)
        val newLang = settingsRepository.settings.value.language
        if (newLang != oldLang) onLanguageChanged(newLang)
    }

    AuraCupertinoTheme(darkTheme = true) {
        val c = CupertinoTheme.colors
        Box(modifier = Modifier.fillMaxSize().background(c.background)) {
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
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(c.background)
                    ) {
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
                                    onPreviewLayout = onPreviewLayout,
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
                                    onOpenAllModules = { navController.navigate(Routes.ALL_MODULES) },
                                    onUpdate = updateSettings,
                                    onRequestBluetoothPermission = onRequestBluetoothPermission,
                                    onOpenNotificationAccess = onOpenNotificationAccess,
                                    onOpenBatterySettings = onOpenBatterySettings,
                                    onCheckUpdates = onCheckUpdates,
                                    onOpenDockEditor = { navController.navigate(Routes.DOCK_EDITOR) },
                                    onStartStopwatch = onStartStopwatch
                                )
                            }
                        }
                        Ios26LiquidGlassTabBar(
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
                composable(Routes.ALL_MODULES) {
                    AllModulesScreen(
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
                    },
                    onOpenAllModules = {
                        showSearch = false
                        navController.navigate(Routes.ALL_MODULES)
                    }
                )
            }

            if (showSplash) {
                AuraSplashOverlay(
                    appVersionName = appVersionName,
                    onFinished = { showSplash = false }
                )
            }
        }
    }
}

@Composable
private fun Ios26LiquidGlassTabBar(
    selectedTab: Int,
    isTurkish: Boolean,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val c = CupertinoTheme.colors
    val tabs = remember(isTurkish) {
        listOf(
            Triple(0, Icons.Rounded.AutoAwesome, if (isTurkish) "Ada" else "Island"),
            Triple(1, Icons.Rounded.CenterFocusStrong, if (isTurkish) "Konum" else "Position"),
            Triple(2, Icons.Rounded.Palette, if (isTurkish) "Görünüm" else "Style"),
            Triple(3, Icons.Rounded.Tune, if (isTurkish) "Davranış" else "Behavior"),
            Triple(4, Icons.Rounded.Widgets, if (isTurkish) "Modüller" else "Modules")
        )
    }
    val capsuleShape = RoundedCornerShape(32.dp)
    val indicatorShape = RoundedCornerShape(28.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .height(62.dp)
            .clip(capsuleShape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xE01C1C20), Color(0xD6101014))
                )
            )
            .border(
                width = 0.8.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.28f),
                        Color.White.copy(alpha = 0.06f),
                        Color.White.copy(alpha = 0.14f)
                    )
                ),
                shape = capsuleShape
            )
            .padding(4.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val tabWidth = maxWidth / tabs.size
            val indicatorOffset by animateDpAsState(
                targetValue = tabWidth * selectedTab,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
                label = "liquid_glass_tab_indicator"
            )

            // Sliding translucent Liquid Glass active pill indicator
            Box(
                modifier = Modifier
                    .offset { IntOffset(indicatorOffset.roundToPx(), 0) }
                    .width(tabWidth)
                    .fillMaxHeight()
                    .clip(indicatorShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.20f),
                                Color.White.copy(alpha = 0.08f)
                            )
                        )
                    )
                    .border(
                        width = 0.7.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.34f),
                                Color.White.copy(alpha = 0.06f)
                            )
                        ),
                        shape = indicatorShape
                    )
            )

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { (idx, icon, label) ->
                    val selected = idx == selectedTab
                    val tint = if (selected) c.blue else Color(0xFF9E9EA6)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onSelectTab(idx) }
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = tint,
                            modifier = Modifier.size(21.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = label,
                            color = tint,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            letterSpacing = (-0.1).sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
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
    onOpenBatteryAdvisor: () -> Unit,
    onOpenAllModules: () -> Unit
) {
    val c = CupertinoTheme.colors
    var query by remember { mutableStateOf("") }
    val entries = remember(isTurkish) {
        listOf(
            SearchEntry(if (isTurkish) "Pil Önerileri (OLED Eco Modu)" else "Battery Tips (OLED Eco)", "pil battery oled eco öneri tasarruf", -2),
            SearchEntry(if (isTurkish) "Tüm Modüller (11/11)" else "All Modules (11/11)", "tüm modüller 11 kayıt navigasyon skor", -3),
            SearchEntry(if (isTurkish) "Boşta Görünüm (Hap / Gizli / Kapalı)" else "Idle Display Mode", "idle boşta hap gizli kapalı", 0),
            SearchEntry(if (isTurkish) "Canlı Önizleme Listesi (15 Modül)" else "Live Preview List (15 Modules)", "önizle müzik dock fener şarj yüz tanıma skor kayıt navigasyon", 0),
            SearchEntry(if (isTurkish) "Açık Kart Boyutu & Yazı" else "Expanded Card Size & Font", "kart boyut dar normal tam geniş yükseklik ölçek yazı", 1),
            SearchEntry(if (isTurkish) "Hizalama Rehberi & Kamera Deliğine Hizala" else "Alignment Guide & Snap", "hizalama rehber yeşil halka kamera deliği", 1),
            SearchEntry(if (isTurkish) "Çentiğin Altında / Deliksiz Ekran" else "Below Notch / No Cutout", "çentik notch alt üst a17 5g deliksiz", 1),
            SearchEntry(if (isTurkish) "P40 Sol Kenar / Cihaz Profilleri" else "P40 Left Edge & Presets", "p40 sol sağ merkez hizalama samsung a17 a36 s25 pixel", 1),
            SearchEntry(if (isTurkish) "4 Düzen Modu (Damla / Uydu / Split / Klasik)" else "4 Expansion Layouts", "damla droplet uydu satellite split klasik düzen animasyon", 2),
            SearchEntry(if (isTurkish) "Animatif Temalar (Fluid Glass, Aurora...)" else "Animated Themes", "fluid glass aurora nabız kuyruklu yıldız prizma kıvılcım", 2),
            SearchEntry(if (isTurkish) "Kendi Tasarımını Yap (Stüdyo)" else "Custom Design Studio", "özel stüdyo ışıma albüm opaklık", -1),
            SearchEntry(if (isTurkish) "Animasyon Hızı & Now Bar Gizleme" else "Animation Speed & Now Bar", "sakin normal hızlı esnek now bar hyperisland", 3),
            SearchEntry(if (isTurkish) "5 Kademeli El Feneri" else "5-Level Flashlight", "fener flashlight parlaklık hüzme", 4),
            SearchEntry(if (isTurkish) "Yüz Tanıma (Hap / Büyük kart)" else "Face ID (Pill / Large Card)", "yüz tanıma face id küre kilit", 4),
            SearchEntry(if (isTurkish) "Sistem Mesajları & Kulaklık Pili" else "System Alerts & Headphones", "sistem mesaj ekran görüntüsü anker jbl freebuds şarj watt", 4)
        )
    }
    val filtered = entries.filter {
        query.isBlank() || it.title.lowercase().contains(query.lowercase()) || it.keywords.contains(query.lowercase())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1C1C1E),
        titleContentColor = Color.White,
        textContentColor = Color.White,
        title = { Text(if (isTurkish) "Ayarlarda Ara" else "Search Settings", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = Color(0xFF8E8E93)) },
                    placeholder = { Text(if (isTurkish) "Damla, uydu, fener, boyut..." else "Droplet, satellite, size...", color = Color(0xFF8E8E93)) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF2C2C2E),
                        unfocusedContainerColor = Color(0xFF2C2C2E),
                        focusedBorderColor = c.blue,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                filtered.take(8).forEach { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                when (entry.targetTab) {
                                    -1 -> onOpenStudio()
                                    -2 -> onOpenBatteryAdvisor()
                                    -3 -> onOpenAllModules()
                                    else -> onSelectTab(entry.targetTab)
                                }
                            }
                            .padding(vertical = 9.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(entry.title, color = c.label, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(if (isTurkish) "Kapat" else "Close", color = c.blue) }
        }
    )
}
