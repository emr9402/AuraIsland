package com.auraisland.app

import android.content.Context
import com.auraisland.core.cache.BitmapLruCache
import com.auraisland.core.prefs.SettingsRepository
import com.auraisland.core.state.IslandStateEngine
import com.auraisland.core.timer.StopwatchTimerController
import com.auraisland.media.MediaSessionMonitor
import com.auraisland.notifications.NotificationActionRegistry
import com.auraisland.notifications.NotificationParser
import com.auraisland.overlay.GestureActionExecutor
import com.auraisland.presets.DevicePresetRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Lightweight manual dependency injection container (zero Hilt/GMS overhead).
 */
class AuraContainer(context: Context) {
    private val appContext = context.applicationContext

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    val settingsRepository = SettingsRepository(appContext)
    val bitmapCache = BitmapLruCache()
    val stateEngine = IslandStateEngine(
        scope = appScope,
        autoCollapseSecondsProvider = { settingsRepository.settings.value.autoCollapseSeconds },
        flashlightModuleEnabledProvider = { settingsRepository.settings.value.enableFlashlightModule }
    )
    val stopwatchController = StopwatchTimerController(stateEngine, appScope)
    val presetRepository = DevicePresetRepository.fromContext(appContext)
    val notificationActions = NotificationActionRegistry()
    val notificationParser = NotificationParser(appContext, bitmapCache, notificationActions)
    val mediaMonitor = MediaSessionMonitor(
        context = appContext,
        stateEngine = stateEngine,
        bitmapCache = bitmapCache,
        isEnabledProvider = {
            settingsRepository.settings.value.enabled &&
                settingsRepository.settings.value.enableAllModules &&
                settingsRepository.settings.value.enableMedia
        },
        keepWhenPausedProvider = { settingsRepository.settings.value.keepMediaWhenPaused }
    )
    val gestureExecutor = GestureActionExecutor(
        context = appContext,
        stateEngine = stateEngine,
        stopwatchController = stopwatchController,
        mediaMonitor = mediaMonitor
    )
}
