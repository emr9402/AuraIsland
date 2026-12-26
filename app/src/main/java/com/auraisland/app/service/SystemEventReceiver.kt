package com.auraisland.app.service

import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.auraisland.core.model.LiveActivity
import com.auraisland.core.model.RingerState
import com.auraisland.core.prefs.SettingsRepository
import com.auraisland.core.state.IslandStateEngine
import kotlin.math.roundToInt

/**
 * Purely event-driven BroadcastReceiver for battery/charging/fast-charge/low-battery,
 * screen on/off (suspends all animations immediately), ringer mode, and Bluetooth accessories.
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
            addAction(AudioManager.RINGER_MODE_CHANGED_ACTION)
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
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
            }
            Intent.ACTION_SCREEN_ON -> {
                stateEngine.setScreenOn(true)
            }
            Intent.ACTION_BATTERY_CHANGED -> {
                if (!settings.enableCharging) return
                handleBatteryChanged(intent)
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
                val name = safeDeviceName(device)
                val battery = extractBluetoothBattery(device)
                stateEngine.postActivity(
                    LiveActivity.BluetoothActivity(
                        deviceName = name,
                        batteryLevel = battery,
                        isConnected = true
                    ),
                    autoDismissAfterMs = 4_200L
                )
            }
            BluetoothDevice.ACTION_ACL_DISCONNECTED -> {
                if (!settings.enableBluetooth) return
                val device = extractBluetoothDevice(intent) ?: return
                val name = safeDeviceName(device)
                stateEngine.postActivity(
                    LiveActivity.BluetoothActivity(
                        deviceName = name,
                        isConnected = false
                    ),
                    autoDismissAfterMs = 2_500L
                )
            }
        }
    }

    private fun handleBatteryChanged(intent: Intent) {
        val settings = settingsRepository.settings.value
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
        if (level < 0) return
        val percent = ((level.toFloat() / scale.toFloat()) * 100f).roundToInt().coerceIn(0, 100)

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN)
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        val voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)

        // Heuristic fast-charging detection (AC + elevated voltage or fast charge extra used by OEMs)
        val isFastCharge = isCharging && (
            plugged == BatteryManager.BATTERY_PLUGGED_AC ||
                voltageMv >= 4350 ||
                intent.getIntExtra("max_charging_current", 0) >= 2_500_000
            )

        val estimatedWatts: Int? = if (isCharging) {
            val maxCurrUa = intent.getIntExtra("max_charging_current", 0)
            val maxVoltUv = intent.getIntExtra("max_charging_voltage", 0)
            if (maxCurrUa > 0 && maxVoltUv > 0) {
                ((maxCurrUa / 1_000_000.0) * (maxVoltUv / 1_000_000.0)).roundToInt().coerceIn(5, 150)
            } else if (isFastCharge) {
                25
            } else {
                10
            }
        } else {
            null
        }

        if (isCharging) {
            lastLowBatteryAlertLevel = 100
            val activity = LiveActivity.ChargingActivity(
                level = percent,
                isCharging = true,
                isFastCharging = isFastCharge,
                estimatedWatts = estimatedWatts,
                isLowBattery = false,
                animationStyle = settings.chargingAnimationStyle
            )
            val justConnected = !wasCharging
            wasCharging = true
            stateEngine.postActivity(activity, autoExpand = justConnected)
        } else {
            if (wasCharging) {
                wasCharging = false
                stateEngine.removeActivity("charging")
            }
            // Low battery alerts at 20% and 10%
            if ((percent <= 10 && lastLowBatteryAlertLevel > 10) ||
                (percent <= 20 && lastLowBatteryAlertLevel > 20)
            ) {
                lastLowBatteryAlertLevel = if (percent <= 10) 10 else 20
                stateEngine.postActivity(
                    LiveActivity.ChargingActivity(
                        level = percent,
                        isCharging = false,
                        isFastCharging = false,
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

    private fun extractBluetoothBattery(device: BluetoothDevice): Int? {
        return try {
            val method = device.javaClass.getMethod("getBatteryLevel")
            val result = method.invoke(device) as? Int ?: return null
            result.takeIf { it in 0..100 }
        } catch (_: Throwable) {
            null
        }
    }
}
