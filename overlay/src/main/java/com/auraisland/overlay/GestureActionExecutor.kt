package com.auraisland.overlay

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.os.Build
import android.provider.MediaStore
import com.auraisland.core.hardware.FlashlightStrengthMath
import com.auraisland.core.model.GestureAction
import com.auraisland.core.model.RingerState
import com.auraisland.core.state.IslandStateEngine
import com.auraisland.core.timer.StopwatchTimerController
import com.auraisland.media.MediaSessionMonitor

/**
 * Executes actions bound to Island gestures and Quick Dock tool tiles.
 */
class GestureActionExecutor(
    private val context: Context,
    private val stateEngine: IslandStateEngine,
    private val stopwatchController: StopwatchTimerController,
    private val mediaMonitor: MediaSessionMonitor
) {
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager

    private var cachedTorchCameraId: String? = null
    private var torchEnabled: Boolean = false
    private var currentTorchLevel: Int = 0
    private var lastActiveTorchLevel: Int = 3

    // Optional hooks supplied by AccessibilityService when active
    var onTakeScreenshot: (() -> Boolean)? = null
    var onLockScreen: (() -> Boolean)? = null

    fun execute(action: GestureAction, launchPackage: String? = null) {
        when (action) {
            GestureAction.EXPAND_ISLAND -> stateEngine.toggleExpand()
            GestureAction.OPEN_QUICK_DOCK -> stateEngine.openQuickDock()
            GestureAction.TOGGLE_FLASHLIGHT -> toggleFlashlight()
            GestureAction.OPEN_CAMERA -> openCamera()
            GestureAction.TOGGLE_STOPWATCH -> stopwatchController.toggleStopwatch()
            GestureAction.TAKE_SCREENSHOT -> onTakeScreenshot?.invoke()
            GestureAction.LOCK_SCREEN -> onLockScreen?.invoke()
            GestureAction.TOGGLE_RINGER_MODE -> cycleRingerMode()
            GestureAction.MEDIA_PLAY_PAUSE -> mediaMonitor.playPause()
            GestureAction.LAUNCH_APP -> if (!launchPackage.isNullOrBlank()) launchApp(launchPackage)
            GestureAction.DISMISS_ACTIVITY -> {
                val id = stateEngine.uiState.value.primaryActivity?.id
                if (id != null) stateEngine.dismissActivity(id)
            }
            GestureAction.NONE -> Unit
        }
    }

    fun maxTorchStrengthLevel(): Int {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return 1
        val manager = cameraManager ?: return 1
        return try {
            val camId = cachedTorchCameraId ?: findTorchCameraId(manager).also { cachedTorchCameraId = it }
                ?: return 1
            manager.getCameraCharacteristics(camId)
                .get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL)
                ?.coerceAtLeast(1) ?: 1
        } catch (_: Throwable) {
            1
        }
    }

    fun supportsVariableTorchStrength(): Boolean = maxTorchStrengthLevel() > 1

    fun setTorchLevel(level: Int): Boolean {
        val clamped = level.coerceIn(0, FlashlightStrengthMath.MAX_USER_STEPS)
        val maxHw = maxTorchStrengthLevel()
        val supportsVar = maxHw > 1
        var hardwareOk = false

        val manager = cameraManager
        if (manager != null) {
            try {
                val camId = cachedTorchCameraId ?: findTorchCameraId(manager).also { cachedTorchCameraId = it }
                if (camId != null) {
                    if (clamped == 0) {
                        manager.setTorchMode(camId, false)
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && supportsVar) {
                        val hwLevel = FlashlightStrengthMath.levelToHardwareStrength(clamped, maxHw)
                        manager.turnOnTorchWithStrengthLevel(camId, hwLevel)
                    } else {
                        manager.setTorchMode(camId, true)
                    }
                    hardwareOk = true
                }
            } catch (_: Throwable) {
                hardwareOk = false
            }
        }

        torchEnabled = clamped > 0
        currentTorchLevel = clamped
        if (clamped > 0) {
            lastActiveTorchLevel = clamped
        }
        stateEngine.setTorchState(
            on = clamped > 0,
            level = clamped,
            supportsVariableStrength = supportsVar
        )
        return hardwareOk
    }

    fun toggleFlashlight(): Boolean {
        val target = if (torchEnabled) 0 else lastActiveTorchLevel.coerceIn(1, FlashlightStrengthMath.MAX_USER_STEPS)
        return setTorchLevel(target)
    }

    fun openCamera(): Boolean {
        val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return tryStart(intent)
    }

    fun openCalculator(): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_APP_CALCULATOR)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (tryStart(intent)) return true
        val fallbacks = listOf(
            "com.sec.android.app.popupcalculator",
            "com.huawei.calculator",
            "com.google.android.calculator",
            "com.miui.calculator",
            "com.android.calculator2"
        )
        return fallbacks.any { launchApp(it) }
    }

    fun openNotes(): Boolean {
        val fallbacks = listOf(
            "com.samsung.android.app.notes",
            "com.huawei.notepad",
            "com.google.android.keep",
            "com.miui.notes",
            "com.android.notes"
        )
        return fallbacks.any { launchApp(it) }
    }

    fun cycleRingerMode(): RingerState {
        val audio = audioManager ?: return RingerState.NORMAL
        val next = when (audio.ringerMode) {
            AudioManager.RINGER_MODE_NORMAL -> AudioManager.RINGER_MODE_VIBRATE
            AudioManager.RINGER_MODE_VIBRATE -> AudioManager.RINGER_MODE_SILENT
            else -> AudioManager.RINGER_MODE_NORMAL
        }
        try {
            if (next != AudioManager.RINGER_MODE_SILENT ||
                notificationManager?.isNotificationPolicyAccessGranted == true
            ) {
                audio.ringerMode = next
            } else {
                audio.ringerMode = AudioManager.RINGER_MODE_VIBRATE
            }
        } catch (_: Throwable) {
            // Silently ignore if DND policy not granted
        }
        val mapped = when (audio.ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> RingerState.SILENT
            AudioManager.RINGER_MODE_VIBRATE -> RingerState.VIBRATE
            else -> RingerState.NORMAL
        }
        stateEngine.setRingerState(mapped)
        return mapped
    }

    fun launchApp(packageName: String): Boolean {
        return try {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            stateEngine.collapse()
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun openAudioOutputPicker(mediaPackageName: String? = null): Boolean {
        val outputIntent = Intent("com.android.systemui.action.LAUNCH_MEDIA_OUTPUT_DIALOG").apply {
            setPackage("com.android.systemui")
            if (!mediaPackageName.isNullOrBlank()) {
                putExtra("package_name", mediaPackageName)
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (tryStart(outputIntent)) return true

        val btIntent = Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return tryStart(btIntent)
    }

    fun openBatteryInfo(): Boolean {
        val intent = Intent(Intent.ACTION_POWER_USAGE_SUMMARY).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return tryStart(intent) || tryStart(
            Intent(android.provider.Settings.ACTION_BATTERY_SAVER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }

    private fun findTorchCameraId(manager: CameraManager): String? {
        return try {
            manager.cameraIdList.firstOrNull { id ->
                val chars = manager.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val isBack = chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK
                hasFlash && isBack
            } ?: manager.cameraIdList.firstOrNull { id ->
                manager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        } catch (_: Throwable) {
            null
        }
    }

    private fun tryStart(intent: Intent): Boolean {
        return try {
            context.startActivity(intent)
            stateEngine.collapse()
            true
        } catch (_: Throwable) {
            false
        }
    }
}
