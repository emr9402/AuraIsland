package com.auraisland.app

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.auraisland.app.service.AuraAccessibilityService
import com.auraisland.app.service.AuraNotificationListenerService
import com.auraisland.app.service.OverlayFallbackService
import com.auraisland.core.model.AppLanguage
import com.auraisland.core.model.CardThemeStyle
import com.auraisland.core.model.CustomDesignConfig
import com.auraisland.core.model.FaceIdDisplayStyle
import com.auraisland.core.model.FaceIdStatus
import com.auraisland.core.model.LiveActivity
import com.auraisland.core.oem.OemHelper
import com.auraisland.core.update.UpdateChecker
import com.auraisland.core.update.UpdateInfo
import com.auraisland.overlay.ui.DemoActivityFactory
import com.auraisland.overlay.ui.PreviewDemoMode
import com.auraisland.presets.DisplayCutoutDetector
import com.auraisland.ui.AuraIslandSettingsApp
import com.auraisland.ui.screens.PermissionStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val permissionStatusState = mutableStateOf(PermissionStatus())
    private val bluetoothGrantedState = mutableStateOf(false)
    private val updateInfoState = mutableStateOf<UpdateInfo?>(null)
    private val updateDownloadProgressState = mutableStateOf<Float?>(null)

    private val btPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        bluetoothGrantedState.value = granted
        if (!granted) {
            Toast.makeText(this, "Kulaklık pili için 'Yakındaki cihazlar' izni gerekir.", Toast.LENGTH_SHORT).show()
        }
    }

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
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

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
                checkForUpdates(silent = true)
            }

            AuraIslandSettingsApp(
                settingsRepository = container.settingsRepository,
                presetRepository = container.presetRepository,
                permissions = permissionStatusState.value,
                appVersionName = BuildConfig.VERSION_NAME,
                bluetoothPermissionGranted = bluetoothGrantedState.value,
                updateInfo = updateInfoState.value,
                updateDownloadProgress = updateDownloadProgressState.value,
                onDownloadUpdate = { startUpdateDownloadAndInstall() },
                onCheckUpdates = { checkForUpdates(silent = false) },
                onRequestBluetoothPermission = { requestBluetoothPermission() },
                onOpenAccessibility = { OemHelper.openAccessibilitySettings(this) },
                onOpenOverlay = { OemHelper.openOverlayPermissionSettings(this) },
                onOpenNotificationAccess = { OemHelper.openNotificationListenerSettings(this) },
                onOpenBatterySettings = { OemHelper.openBatterySettings(this) },
                onAutoDetectCutout = { autoDetectAndSaveCutout() },
                onStartStopwatch = { container.stopwatchController.toggleStopwatch() },
                onStartQuickTimer = { ms -> container.stopwatchController.startTimer(ms) },
                onTriggerDemoOnIsland = { demo -> triggerDemoOnRealIsland(demo) },
                onShowAllPreview = { showAllDemoBundleOnRealIsland() },
                onClearIsland = { container.stateEngine.clearAllActivities() },
                onTestStudioOnIsland = { cfg -> testStudioOnRealIsland(cfg) },
                onTestAnimation = {
                    val activity = DemoActivityFactory.build(PreviewDemoMode.MEDIA, container.settingsRepository.settings.value)
                    container.stateEngine.postActivity(activity, autoDismissAfterMs = 4_000L, autoExpand = true)
                },
                onPreviewLayout = {
                    val activity = DemoActivityFactory.build(PreviewDemoMode.MEDIA, container.settingsRepository.settings.value)
                    container.stateEngine.postActivity(activity, autoDismissAfterMs = 4_500L, autoExpand = true)
                },
                onLanguageChanged = { _: AppLanguage -> recreate() }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        refreshPermissions()
        syncFallbackService()
    }

    private fun triggerDemoOnRealIsland(demo: PreviewDemoMode) {
        val container = (application as AuraIslandApp).container
        val settings = container.settingsRepository.settings.value
        if (demo == PreviewDemoMode.FACE_ID) {
            val expandCard = settings.faceIdDisplayStyle == FaceIdDisplayStyle.LARGE_CARD
            lifecycleScope.launch {
                container.stateEngine.postActivity(
                    LiveActivity.FaceIdActivity(status = FaceIdStatus.SCANNING),
                    autoExpand = expandCard
                )
                delay(1_500L)
                container.stateEngine.postActivity(
                    LiveActivity.FaceIdActivity(status = FaceIdStatus.UNLOCKED),
                    autoDismissAfterMs = 2_800L,
                    autoExpand = expandCard
                )
            }
            return
        }
        val activity = DemoActivityFactory.build(demo, settings)
        val expand = demo == PreviewDemoMode.DOCK || demo == PreviewDemoMode.CHARGING ||
            demo == PreviewDemoMode.EARBUDS || demo == PreviewDemoMode.OVER_EAR ||
            demo == PreviewDemoMode.CAR || demo == PreviewDemoMode.CALL ||
            demo == PreviewDemoMode.MEDIA || demo == PreviewDemoMode.WHATSAPP ||
            demo == PreviewDemoMode.FLASHLIGHT || demo == PreviewDemoMode.RECORDING ||
            demo == PreviewDemoMode.NAVIGATION || demo == PreviewDemoMode.TIMER
        container.stateEngine.postActivity(activity, autoDismissAfterMs = 8_000L, autoExpand = expand)
    }

    private fun showAllDemoBundleOnRealIsland() {
        val container = (application as AuraIslandApp).container
        val settings = container.settingsRepository.settings.value
        val recording = DemoActivityFactory.build(PreviewDemoMode.RECORDING, settings)
        val nav = DemoActivityFactory.build(PreviewDemoMode.NAVIGATION, settings)
        val call = DemoActivityFactory.build(PreviewDemoMode.CALL, settings)
        val media = DemoActivityFactory.build(PreviewDemoMode.MEDIA, settings)
        container.stateEngine.postMultiActivityBundle(
            bundle = listOf(recording, nav, call, media),
            autoDismissAfterMs = 14_000L
        )
        container.stateEngine.expand()
    }

    private fun testStudioOnRealIsland(cfg: CustomDesignConfig) {
        val container = (application as AuraIslandApp).container
        container.settingsRepository.update {
            it.copy(cardTheme = CardThemeStyle.CUSTOM_STUDIO, customDesign = cfg)
        }
        val media = DemoActivityFactory.build(PreviewDemoMode.MEDIA, container.settingsRepository.settings.value)
        container.stateEngine.postActivity(media, autoDismissAfterMs = 7_000L, autoExpand = true)
    }

    private fun checkForUpdates(silent: Boolean) {
        lifecycleScope.launch {
            val info = UpdateChecker.checkLatestRelease(currentVersion = BuildConfig.VERSION_NAME)
            updateInfoState.value = info
            if (!silent) {
                val msg = if (info != null) {
                    "Yeni sürüm bulundu: v${info.versionName}"
                } else {
                    "AuraIsland güncel (v${BuildConfig.VERSION_NAME})"
                }
                Toast.makeText(this@MainActivity, msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startUpdateDownloadAndInstall() {
        val info = updateInfoState.value ?: return
        val apkUrl = info.apkDownloadUrl
        if (apkUrl.isNullOrBlank()) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(info.htmlUrl)))
            } catch (_: Throwable) {
            }
            return
        }
        updateDownloadProgressState.value = 0.02f
        lifecycleScope.launch {
            val apkFile = UpdateChecker.downloadApk(this@MainActivity, apkUrl) { progress ->
                updateDownloadProgressState.value = progress
            }
            updateDownloadProgressState.value = null
            if (apkFile != null) {
                UpdateChecker.installApk(this@MainActivity, apkFile)
            } else {
                Toast.makeText(this@MainActivity, "APK indirilemedi. GitHub Releases sayfası açılıyor.", Toast.LENGTH_SHORT).show()
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(info.htmlUrl)))
                } catch (_: Throwable) {
                }
            }
        }
    }

    private fun requestBluetoothPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED) {
                bluetoothGrantedState.value = true
                Toast.makeText(this, "Kulaklık pili izni zaten aktif.", Toast.LENGTH_SHORT).show()
            } else {
                btPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
            }
        } else {
            bluetoothGrantedState.value = true
            Toast.makeText(this, "Android 11 ve altında ek izin gerekmez.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun autoDetectAndSaveCutout() {
        val container = (application as AuraIslandApp).container
        val detected = DisplayCutoutDetector.detectFromView(window.decorView)
        if (detected != null) {
            container.settingsRepository.update {
                it.copy(
                    autoCutoutDetected = true,
                    detectedAnchor = detected.anchorMode,
                    cutoutEdgeMarginDp = detected.edgeMarginDp,
                    cutoutWidthDp = detected.cutoutWidthDp,
                    cutoutLeftDp = detected.cutoutLeftDp,
                    cutoutRightDp = detected.cutoutRightDp,
                    cutoutTopDp = detected.cutoutTopDp,
                    cutoutBottomDp = detected.cutoutBottomDp,
                    offsetXDp = detected.offsetXDp,
                    offsetYDp = detected.offsetYDp,
                    compactWidthDp = detected.compactWidthDp,
                    compactHeightDp = detected.compactHeightDp,
                    cornerRadiusDp = detected.cornerRadiusDp
                )
            }
            Toast.makeText(this, "Kamera algılandı: ${detected.anchorMode.name} (alt: ${detected.cutoutBottomDp.toInt()} dp)", Toast.LENGTH_SHORT).show()
        } else {
            val matched = container.presetRepository.matchCurrentDevice()
            container.settingsRepository.update {
                it.copy(
                    autoCutoutDetected = true,
                    selectedPresetId = matched.id,
                    detectedAnchor = matched.anchorMode,
                    cutoutEdgeMarginDp = matched.edgeMarginDp,
                    cutoutWidthDp = matched.cutoutWidthDp,
                    cutoutLeftDp = 0f,
                    cutoutRightDp = 0f,
                    cutoutTopDp = 0f,
                    cutoutBottomDp = matched.cutoutBottomDp,
                    offsetXDp = matched.offsetXDp,
                    offsetYDp = 0f,
                    compactWidthDp = matched.compactWidthDp,
                    compactHeightDp = matched.compactHeightDp,
                    cornerRadiusDp = matched.cornerRadiusDp
                )
            }
            Toast.makeText(this, "Profil uygulandı: ${matched.modelName}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun refreshPermissions() {
        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
        val batteryOk = pm?.isIgnoringBatteryOptimizations(packageName) == true
        val accessibilityOk = AuraAccessibilityService.isRunning || isAccessibilityServiceEnabledInSettings()
        val overlayOk = Settings.canDrawOverlays(this)
        val notifOk = AuraNotificationListenerService.isConnected || isNotificationListenerEnabledInSettings()

        bluetoothGrantedState.value = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        } else true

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
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES).orEmpty()
        val target = ComponentName(this, AuraAccessibilityService::class.java).flattenToString()
        return enabled.contains(target, ignoreCase = true)
    }

    private fun isNotificationListenerEnabledInSettings(): Boolean {
        val enabled = Settings.Secure.getString(contentResolver, "enabled_notification_listeners").orEmpty()
        val target = ComponentName(this, AuraNotificationListenerService::class.java).flattenToString()
        return enabled.contains(target, ignoreCase = true)
    }
}
