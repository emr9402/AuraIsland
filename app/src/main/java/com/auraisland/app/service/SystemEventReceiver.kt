package com.auraisland.app.service

import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHeadset
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Build
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.auraisland.core.bluetooth.BluetoothAccessoryCatalog
import com.auraisland.core.model.FaceIdStatus
import com.auraisland.core.model.LiveActivity
import com.auraisland.core.model.RingerState
import com.auraisland.core.prefs.SettingsRepository
import com.auraisland.core.state.IslandStateEngine
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Purely event-driven BroadcastReceiver for:
 * - Battery / live Watt, Voltage, Temperature / auto-hide timer / low battery
 * - Screen ON/OFF & Unlock (Face ID animation when showOnLockScreen is enabled)
 * - Ringer mode
 * - All Bluetooth headphones, earbuds & car audio (brand + category + battery + GATT fallback)
 */
class SystemEventReceiver(
    private val stateEngine: IslandStateEngine,
    private val settingsRepository: SettingsRepository
) : BroadcastReceiver() {

    private var lastLowBatteryAlertLevel: Int = 100
    private var wasCharging: Boolean = false
    private var registered = false

    fun register(context: Context) {
        if (registered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
            addAction(ACTION_BATTERY_LEVEL_CHANGED)
            addAction(BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED)
            addAction(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED)
        }
        ContextCompat.registerReceiver(context, this, filter, ContextCompat.RECEIVER_EXPORTED)
        registered = true
    }

    fun unregister(context: Context) {
        if (!registered) return
        try {
            context.unregisterReceiver(this)
        } catch (_: Throwable) {
        }
        registered = false
    }

    override fun onReceive(context: Context, intent: Intent) {
        val settings = settingsRepository.settings.value
        when (intent.action) {
            Intent.ACTION_SCREEN_OFF -> {
                stateEngine.setScreenOn(false)
                stateEngine.setLocked(true, settings.showOnLockScreen)
            }
            Intent.ACTION_SCREEN_ON -> {
                stateEngine.setScreenOn(true)
                if (settings.showOnLockScreen && settings.enableFaceId && settings.enableAllModules) {
                    val expand = settings.faceIdDisplayStyle == com.auraisland.core.model.FaceIdDisplayStyle.LARGE_CARD
                    stateEngine.postActivity(
                        LiveActivity.FaceIdActivity(status = FaceIdStatus.SCANNING),
                        autoDismissAfterMs = 2_000L,
                        autoExpand = expand
                    )
                }
            }
            Intent.ACTION_USER_PRESENT -> {
                stateEngine.setLocked(false, settings.showOnLockScreen)
                if (settings.showOnLockScreen && settings.enableFaceId && settings.enableAllModules) {
                    val expand = settings.faceIdDisplayStyle == com.auraisland.core.model.FaceIdDisplayStyle.LARGE_CARD
                    stateEngine.postActivity(
                        LiveActivity.FaceIdActivity(status = FaceIdStatus.UNLOCKED),
                        autoDismissAfterMs = 1_800L,
                        autoExpand = expand
                    )
                }
            }
            Intent.ACTION_BATTERY_CHANGED -> {
                if (!settings.enableCharging) return
                handleBatteryChanged(context, intent)
            }
            Intent.ACTION_POWER_CONNECTED -> {
                if (!settings.enableCharging) return
                wasCharging = true
            }
            Intent.ACTION_POWER_DISCONNECTED -> {
                wasCharging = false
                stateEngine.removeActivity("charging")
            }
            AudioManager.RINGER_MODE_CHANGED_ACTION -> {
                val ringer = when (intent.getIntExtra(AudioManager.EXTRA_RINGER_MODE, AudioManager.RINGER_MODE_NORMAL)) {
                    AudioManager.RINGER_MODE_SILENT -> RingerState.SILENT
                    AudioManager.RINGER_MODE_VIBRATE -> RingerState.VIBRATE
                    else -> RingerState.NORMAL
                }
                stateEngine.setRingerState(ringer)
                if (settings.enableRinger) {
                    stateEngine.postActivity(
                        LiveActivity.RingerModeActivity(mode = ringer),
                        autoDismissAfterMs = 2_400L
                    )
                }
            }
            BluetoothDevice.ACTION_ACL_CONNECTED -> {
                if (!settings.enableBluetooth) return
                val device = extractBluetoothDevice(intent) ?: return
                publishBluetoothConnected(context, device, -1)
            }
            ACTION_BATTERY_LEVEL_CHANGED -> {
                if (!settings.enableBluetooth) return
                val device = extractBluetoothDevice(intent) ?: return
                val level = intent.getIntExtra(EXTRA_BATTERY_LEVEL, -1)
                if (level in 0..100) {
                    publishBluetoothConnected(context, device, level)
                }
            }
            BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED,
            BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED -> {
                if (!settings.enableBluetooth) return
                val state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE, -1)
                val device = extractBluetoothDevice(intent) ?: return
                if (state == BluetoothProfile.STATE_CONNECTED) {
                    publishBluetoothConnected(context, device, -1)
                }
            }
            BluetoothDevice.ACTION_ACL_DISCONNECTED -> {
                if (!settings.enableBluetooth) return
                val device = extractBluetoothDevice(intent) ?: return
                val name = safeDeviceName(device)
                val cls = safeDeviceClass(device)
                val classified = BluetoothAccessoryCatalog.classify(name, cls)
                stateEngine.postActivity(
                    LiveActivity.BluetoothActivity(
                        deviceName = name,
                        isConnected = false,
                        brand = classified.brand,
                        category = classified.category
                    ),
                    autoDismissAfterMs = 2_500L
                )
            }
        }
    }

    private fun publishBluetoothConnected(context: Context, device: BluetoothDevice, intentLevel: Int) {
        val name = safeDeviceName(device)
        val cls = safeDeviceClass(device)
        val classified = BluetoothAccessoryCatalog.classify(name, cls)
        val snapshot = BluetoothBatteryReader.readSnapshot(device, intentLevel)

        stateEngine.postActivity(
            LiveActivity.BluetoothActivity(
                deviceName = name,
                batteryLevel = snapshot.overallLevel,
                isConnected = true,
                brand = classified.brand,
                category = classified.category,
                leftBattery = snapshot.leftLevel,
                rightBattery = snapshot.rightLevel,
                caseBattery = snapshot.caseLevel
            ),
            autoDismissAfterMs = 5_000L,
            autoExpand = true
        )

        // One-shot GATT Battery Service read if system didn't provide a battery percentage
        if (snapshot.overallLevel == null) {
            BluetoothBatteryReader.readGattBatteryOnce(context, device) { gattLevel ->
                stateEngine.postActivity(
                    LiveActivity.BluetoothActivity(
                        deviceName = name,
                        batteryLevel = gattLevel,
                        isConnected = true,
                        brand = classified.brand,
                        category = classified.category
                    ),
                    autoDismissAfterMs = 4_500L
                )
            }
        }
    }

    private fun handleBatteryChanged(context: Context, intent: Intent) {
        val settings = settingsRepository.settings.value
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        if (level < 0) return
        val percent = ((level.toFloat() / scale.toFloat()) * 100f).roundToInt().coerceIn(0, 100)

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0).takeIf { it > 0 }
        val tempTenthsC = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0).takeIf { it > 0 }

        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val rawCurrentNow = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW) ?: 0
        // Some OEMs report µA, some mA — normalize to mA safely
        val currentMa: Int? = if (rawCurrentNow != 0 && rawCurrentNow != Int.MIN_VALUE) {
            val absVal = abs(rawCurrentNow)
            if (absVal > 20_000) (absVal / 1000) else absVal
        } else null

        val maxCurrUa = intent.getIntExtra("max_charging_current", 0)
        val maxVoltUv = intent.getIntExtra("max_charging_voltage", 0)
        val isFastCharge = isCharging && (
            plugged == BatteryManager.BATTERY_PLUGGED_AC ||
                (voltageMv ?: 0) >= 4350 ||
                maxCurrUa >= 2_500_000 ||
                (currentMa ?: 0) >= 2_200
            )

        val estimatedWatts: Int? = if (isCharging) {
            when {
                currentMa != null && voltageMv != null && currentMa > 200 ->
                    ((currentMa / 1000.0) * (voltageMv / 1000.0)).roundToInt().coerceIn(3, 150)
                maxCurrUa > 0 && maxVoltUv > 0 ->
                    ((maxCurrUa / 1_000_000.0) * (maxVoltUv / 1_000_000.0)).roundToInt().coerceIn(5, 150)
                isFastCharge -> 25
                else -> 10
            }
        } else null

        if (isCharging) {
            lastLowBatteryAlertLevel = 100
            val sysRemainingMs = try {
                bm?.computeChargeTimeRemaining() ?: -1L
            } catch (_: Throwable) {
                -1L
            }
            val estimatedChargeTimeMinutes: Int? = when {
                percent >= 100 -> null
                sysRemainingMs > 0L -> (sysRemainingMs / 60_000L).toInt().coerceIn(1, 600)
                else -> {
                    val minsPerPct = when {
                        (estimatedWatts ?: 0) >= 40 -> 0.85f
                        isFastCharge -> 1.25f
                        else -> 2.1f
                    }
                    ((100 - percent) * minsPerPct).roundToInt().coerceIn(1, 600)
                }
            }
            val activity = LiveActivity.ChargingActivity(
                level = percent,
                isCharging = true,
                isFastCharging = isFastCharge,
                estimatedWatts = estimatedWatts,
                voltageMv = voltageMv,
                temperatureTenthsC = tempTenthsC,
                currentMa = currentMa,
                estimatedChargeTimeMinutes = estimatedChargeTimeMinutes,
                isLowBattery = false,
                animationStyle = settings.chargingAnimationStyle
            )
            val justConnected = !wasCharging
            wasCharging = true
            val autoHideMs = if (settings.chargingAutoHideSeconds > 0 && justConnected) {
                settings.chargingAutoHideSeconds * 1_000L
            } else null
            stateEngine.postActivity(activity, autoDismissAfterMs = autoHideMs, autoExpand = justConnected)
        } else {
            if (wasCharging) {
                wasCharging = false
                stateEngine.removeActivity("charging")
            }
            if ((percent <= 10 && lastLowBatteryAlertLevel > 10) ||
                (percent <= 20 && lastLowBatteryAlertLevel > 20)
            ) {
                lastLowBatteryAlertLevel = if (percent <= 10) 10 else 20
                stateEngine.postActivity(
                    LiveActivity.ChargingActivity(
                        level = percent,
                        isCharging = false,
                        isFastCharging = false,
                        voltageMv = voltageMv,
                        temperatureTenthsC = tempTenthsC,
                        isLowBattery = true,
                        animationStyle = settings.chargingAnimationStyle
                    ),
                    autoDismissAfterMs = 5_000L,
                    autoExpand = true
                )
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun extractBluetoothDevice(intent: Intent): BluetoothDevice? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        }
    }

    private fun safeDeviceName(device: BluetoothDevice): String {
        return try {
            device.name ?: "Bluetooth Cihazı"
        } catch (_: SecurityException) {
            "Bluetooth Cihazı"
        }
    }

    private fun safeDeviceClass(device: BluetoothDevice): Int {
        return try {
            device.bluetoothClass?.deviceClass ?: 0
        } catch (_: SecurityException) {
            0
        }
    }

    companion object {
        private const val ACTION_BATTERY_LEVEL_CHANGED = "android.bluetooth.device.action.BATTERY_LEVEL_CHANGED"
        private const val EXTRA_BATTERY_LEVEL = "android.bluetooth.device.extra.BATTERY_LEVEL"
    }
}
