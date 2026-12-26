package com.auraisland.app

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import com.auraisland.app.service.AuraAccessibilityService
import com.auraisland.app.service.AuraNotificationListenerService
import com.auraisland.app.service.OverlayFallbackService
import com.auraisland.core.model.AppLanguage
import com.auraisland.core.oem.OemHelper
import com.auraisland.presets.DisplayCutoutDetector
import com.auraisland.ui.AuraIslandSettingsApp
import com.auraisland.ui.screens.PermissionStatus
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val permissionStatusState = mutableStateOf(PermissionStatus())

    override fun attachBaseContext(newBase: Context) {
        val prefs = newBase.getSharedPreferences("aura_island_prefs", Context.MODE_PRIVATE)
        val raw = prefs.getString("settings_json_v1", "").orEmpty()
        val langTag = when {
            raw.contains("\"ENGLISH\"") -> "en"
            raw.contains("\"SYSTEM\"") -> null
            else -> "tr"
        }
        val wrapped = if (langTag != null) {
            val locale = Locale(langTag)
            Locale.setDefault(locale)
            val config = Configuration(newBase.resources.configuration)
            config.setLocale(locale)
            newBase.createConfigurationContext(config)
        } else {
            newBase
        }
        super.attachBaseContext(wrapped)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as AuraIslandApp).container
        refreshPermissions()
        syncFallbackService()

        setContent {
            LaunchedEffect(Unit) {
                window.decorView.post {
                    if (!container.settingsRepository.settings.value.autoCutoutDetected) {
                        autoDetectAndSaveCutout()
                    }
                }
            }

            AuraIslandSettingsApp(
                settingsRepository = container.settingsRepository,
                presetRepository = container.presetRepository,
                permissions = permissionStatusState.value,
                onOpenAccessibility = { OemHelper.openAccessibilitySettings(this) },
                onOpenOverlay = { OemHelper.openOverlayPermissionSettings(this) },
                onOpenNotificationAccess = { OemHelper.openNotificationListenerSettings(this) },
                onOpenBatterySettings = { OemHelper.openBatterySettings(this) },
                onAutoDetectCutout = { autoDetectAndSaveCutout() },
                onStartStopwatch = { container.stopwatchController.toggleStopwatch() },
                onStartQuickTimer = { durationMs -> container.stopwatchController.startTimer(durationMs) },
                onLanguageChanged = { _: AppLanguage -> recreate() }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        refreshPermissions()
        syncFallbackService()
    }

    private fun autoDetectAndSaveCutout() {
        val container = (application as AuraIslandApp).container
        val detected = DisplayCutoutDetector.detectFromView(window.decorView)
        if (detected != null) {
            container.settingsRepository.update {
                it.copy(
                    autoCutoutDetected = true,
                    offsetXDp = detected.offsetXDp,
                    offsetYDp = detected.offsetYDp,
                    compactWidthDp = detected.compactWidthDp,
                    compactHeightDp = detected.compactHeightDp,
                    cornerRadiusDp = detected.cornerRadiusDp
                )
            }
        } else {
            val matched = container.presetRepository.matchCurrentDevice()
            container.settingsRepository.update {
                it.copy(
                    autoCutoutDetected = true,
                    selectedPresetId = matched.id,
                    offsetXDp = matched.offsetXDp,
                    offsetYDp = matched.offsetYDp,
                    compactWidthDp = matched.compactWidthDp,
                    compactHeightDp = matched.compactHeightDp,
                    cornerRadiusDp = matched.cornerRadiusDp
                )
            }
        }
    }

    private fun refreshPermissions() {
        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
        val batteryOk = pm?.isIgnoringBatteryOptimizations(packageName) == true
        val accessibilityOk = AuraAccessibilityService.isRunning || isAccessibilityServiceEnabledInSettings()
        val overlayOk = Settings.canDrawOverlays(this)
        val notifOk = AuraNotificationListenerService.isConnected || isNotificationListenerEnabledInSettings()

        permissionStatusState.value = PermissionStatus(
            accessibilityEnabled = accessibilityOk,
            overlayPermissionGranted = overlayOk,
            notificationListenerEnabled = notifOk,
            batteryOptimizationIgnored = batteryOk
        )
    }

    private fun syncFallbackService() {
        val container = (application as AuraIslandApp).container
        val settings = container.settingsRepository.settings.value
        val shouldRunFallback = settings.enabled &&
            settings.useFallbackOverlay &&
            !AuraAccessibilityService.isRunning &&
            Settings.canDrawOverlays(this)

        val intent = Intent(this, OverlayFallbackService::class.java)
        if (shouldRunFallback) {
            ContextCompat.startForegroundService(this, intent)
        } else {
            stopService(intent)
        }
    }

    private fun isAccessibilityServiceEnabledInSettings(): Boolean {
        val enabled = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ).orEmpty()
        val target = ComponentName(this, AuraAccessibilityService::class.java).flattenToString()
        return enabled.contains(target, ignoreCase = true)
    }

    private fun isNotificationListenerEnabledInSettings(): Boolean {
        val enabled = Settings.Secure.getString(
            contentResolver,
            "enabled_notification_listeners"
        ).orEmpty()
        val target = ComponentName(this, AuraNotificationListenerService::class.java).flattenToString()
        return enabled.contains(target, ignoreCase = true)
    }
}
