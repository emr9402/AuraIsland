package com.auraisland.app.service

import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.os.Build
import java.util.UUID

data class BluetoothBatterySnapshot(
    val overallLevel: Int? = null,
    val leftLevel: Int? = null,
    val rightLevel: Int? = null,
    val caseLevel: Int? = null
)

/**
 * Reads Bluetooth headphone/accessory battery levels across Android OEMs:
 * 1. Intent extra (BATTERY_LEVEL_CHANGED)
 * 2. Hidden system method BluetoothDevice.getBatteryLevel()
 * 3. Android 10+ metadata keys for Left / Right / Case (TWS earbuds supporting FastPair/metadata)
 * 4. Optional one-shot BLE GATT Battery Service (0x180F / 0x2A19) read
 */
object BluetoothBatteryReader {

    private val BATTERY_SERVICE_UUID = UUID.fromString("0000180f-0000-1000-8000-00805f9b34fb")
    private val BATTERY_LEVEL_CHAR_UUID = UUID.fromString("00002a19-0000-1000-8000-00805f9b34fb")

    // Standard Android BluetoothDevice metadata keys
    private const val METADATA_MAIN_BATTERY = 18
    private const val METADATA_UNTETHERED_LEFT_BATTERY = 10
    private const val METADATA_UNTETHERED_RIGHT_BATTERY = 11
    private const val METADATA_UNTETHERED_CASE_BATTERY = 12

    fun readSnapshot(device: BluetoothDevice, intentExtraLevel: Int = -1): BluetoothBatterySnapshot {
        var overall: Int? = intentExtraLevel.takeIf { it in 0..100 }
        if (overall == null) {
            overall = invokeGetBatteryLevel(device)
        }

        val left = readMetadataInt(device, METADATA_UNTETHERED_LEFT_BATTERY)
        val right = readMetadataInt(device, METADATA_UNTETHERED_RIGHT_BATTERY)
        val caseBat = readMetadataInt(device, METADATA_UNTETHERED_CASE_BATTERY)
        if (overall == null) {
            overall = readMetadataInt(device, METADATA_MAIN_BATTERY)
        }
        if (overall == null && (left != null || right != null)) {
            val parts = listOfNotNull(left, right)
            overall = parts.minOrNull()
        }

        return BluetoothBatterySnapshot(
            overallLevel = overall,
            leftLevel = left,
            rightLevel = right,
            caseLevel = caseBat
        )
    }

    fun readGattBatteryOnce(
        context: Context,
        device: BluetoothDevice,
        onLevel: (Int) -> Unit
    ) {
        try {
            if (device.type != BluetoothDevice.DEVICE_TYPE_LE &&
                device.type != BluetoothDevice.DEVICE_TYPE_DUAL
            ) {
                return
            }
            device.connectGatt(
                context,
                false,
                object : BluetoothGattCallback() {
                    override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
                        if (newState == BluetoothProfile.STATE_CONNECTED) {
                            try {
                                gatt.discoverServices()
                            } catch (_: SecurityException) {
                                gatt.close()
                            }
                        } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                            try {
                                gatt.close()
                            } catch (_: Throwable) {
                            }
                        }
                    }

                    override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
                        if (status != BluetoothGatt.GATT_SUCCESS) {
                            safeClose(gatt)
                            return
                        }
                        val ch = gatt.getService(BATTERY_SERVICE_UUID)?.getCharacteristic(BATTERY_LEVEL_CHAR_UUID)
                        if (ch == null) {
                            safeClose(gatt)
                            return
                        }
                        try {
                            gatt.readCharacteristic(ch)
                        } catch (_: Throwable) {
                            safeClose(gatt)
                        }
                    }

                    @Suppress("DEPRECATION")
                    override fun onCharacteristicRead(
                        gatt: BluetoothGatt,
                        characteristic: BluetoothGattCharacteristic,
                        status: Int
                    ) {
                        if (status == BluetoothGatt.GATT_SUCCESS && characteristic.uuid == BATTERY_LEVEL_CHAR_UUID) {
                            val bytes = characteristic.value
                            if (bytes != null && bytes.isNotEmpty()) {
                                val pct = bytes[0].toInt() and 0xFF
                                if (pct in 0..100) onLevel(pct)
                            }
                        }
                        safeClose(gatt)
                    }

                    override fun onCharacteristicRead(
                        gatt: BluetoothGatt,
                        characteristic: BluetoothGattCharacteristic,
                        value: ByteArray,
                        status: Int
                    ) {
                        if (status == BluetoothGatt.GATT_SUCCESS && characteristic.uuid == BATTERY_LEVEL_CHAR_UUID && value.isNotEmpty()) {
                            val pct = value[0].toInt() and 0xFF
                            if (pct in 0..100) onLevel(pct)
                        }
                        safeClose(gatt)
                    }

                    private fun safeClose(gatt: BluetoothGatt) {
                        try {
                            gatt.disconnect()
                            gatt.close()
                        } catch (_: Throwable) {
                        }
                    }
                }
            )
        } catch (_: Throwable) {
            // SecurityException or OEM Bluetooth quirk — ignore cleanly
        }
    }

    private fun invokeGetBatteryLevel(device: BluetoothDevice): Int? {
        return try {
            val method = device.javaClass.getMethod("getBatteryLevel")
            val result = method.invoke(device) as? Int ?: return null
            result.takeIf { it in 0..100 }
        } catch (_: Throwable) {
            null
        }
    }

    private fun readMetadataInt(device: BluetoothDevice, key: Int): Int? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        return try {
            val method = device.javaClass.getMethod("getMetadata", Int::class.javaPrimitiveType)
            val raw = method.invoke(device, key) as? ByteArray ?: return null
            String(raw).trim().toIntOrNull()?.takeIf { it in 0..100 }
        } catch (_: Throwable) {
            null
        }
    }
}
