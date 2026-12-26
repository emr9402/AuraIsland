package com.auraisland.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.auraisland.core.model.AppLanguage
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.prefs.SettingsRepository
import com.auraisland.presets.DevicePresetRepository
import com.auraisland.ui.screens.AppearanceSettingsScreen
import com.auraisland.ui.screens.GesturesQuickDockScreen
import com.auraisland.ui.screens.LiveActivitiesScreen
import com.auraisland.ui.screens.MainSettingsScreen
import com.auraisland.ui.screens.OemBatteryPrivacyScreen
import com.auraisland.ui.screens.OnboardingWizardScreen
import com.auraisland.ui.screens.PermissionStatus
import com.auraisland.ui.screens.PositionPresetsScreen
import com.auraisland.ui.theme.AuraCupertinoTheme
import java.util.Locale

private object Routes {
    const val ONBOARDING = "onboarding"
    const val MAIN = "main"
    const val APPEARANCE = "appearance"
    const val POSITION = "position"
    const val ACTIVITIES = "activities"
    const val GESTURES = "gestures"
    const val OEM_BATTERY = "oem_battery"
}

@Composable
fun AuraIslandSettingsApp(
    settingsRepository: SettingsRepository,
    presetRepository: DevicePresetRepository,
    permissions: PermissionStatus,
    onOpenAccessibility: () -> Unit,
    onOpenOverlay: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onAutoDetectCutout: () -> Unit,
    onStartStopwatch: () -> Unit,
    onStartQuickTimer: (Long) -> Unit,
    onLanguageChanged: (AppLanguage) -> Unit
) {
    val settings by settingsRepository.settings.collectAsState()
    val isTurkish = when (settings.language) {
        AppLanguage.TURKISH -> true
        AppLanguage.ENGLISH -> false
        AppLanguage.SYSTEM -> Locale.getDefault().language.startsWith("tr", ignoreCase = true)
    }

    val navController = rememberNavController()
    val startDestination = if (settings.onboardingCompleted) Routes.MAIN else Routes.ONBOARDING

    val updateSettings: ((AuraSettings) -> AuraSettings) -> Unit = { transform ->
        val oldLang = settings.language
        settingsRepository.update(transform)
        val newLang = settingsRepository.settings.value.language
        if (newLang != oldLang) {
            onLanguageChanged(newLang)
        }
    }

    AuraCupertinoTheme {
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
                        navController.navigate(Routes.MAIN) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.MAIN) {
                MainSettingsScreen(
                    settings = settings,
                    permissions = permissions,
                    isTurkish = isTurkish,
                    onToggleEnabled = { enabled -> updateSettings { it.copy(enabled = enabled) } },
                    onNavigateAppearance = { navController.navigate(Routes.APPEARANCE) },
                    onNavigatePosition = { navController.navigate(Routes.POSITION) },
                    onNavigateActivities = { navController.navigate(Routes.ACTIVITIES) },
                    onNavigateGestures = { navController.navigate(Routes.GESTURES) },
                    onNavigateOemBattery = { navController.navigate(Routes.OEM_BATTERY) },
                    onNavigateWizard = { navController.navigate(Routes.ONBOARDING) }
                )
            }
            composable(Routes.APPEARANCE) {
                AppearanceSettingsScreen(
                    settings = settings,
                    isTurkish = isTurkish,
                    onUpdate = updateSettings,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.POSITION) {
                PositionPresetsScreen(
                    settings = settings,
                    presetRepository = presetRepository,
                    isTurkish = isTurkish,
                    onUpdate = updateSettings,
                    onAutoDetectCutout = onAutoDetectCutout,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.ACTIVITIES) {
                LiveActivitiesScreen(
                    settings = settings,
                    isTurkish = isTurkish,
                    onUpdate = updateSettings,
                    onStartStopwatch = onStartStopwatch,
                    onStartQuickTimer = onStartQuickTimer,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.GESTURES) {
                GesturesQuickDockScreen(
                    settings = settings,
                    isTurkish = isTurkish,
                    onUpdate = updateSettings,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.OEM_BATTERY) {
                OemBatteryPrivacyScreen(
                    settings = settings,
                    isTurkish = isTurkish,
                    onUpdate = updateSettings,
                    onOpenBatterySettings = onOpenBatterySettings,
                    onOpenAccessibility = onOpenAccessibility,
                    onOpenOverlay = onOpenOverlay,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
