package com.auraisland.core.oem

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

enum class OemType {
    SAMSUNG,
    HUAWEI,
    HONOR,
    XIAOMI,
    OPPO_REALME_ONEPLUS,
    VIVO,
    PIXEL,
    NOTHING,
    MOTOROLA,
    OTHER
}

object OemHelper {

    fun detectOem(
        manufacturer: String = Build.MANUFACTURER.orEmpty(),
        brand: String = Build.BRAND.orEmpty()
    ): OemType {
        val m = manufacturer.lowercase()
        val b = brand.lowercase()
        return when {
            m.contains("samsung") || b.contains("samsung") -> OemType.SAMSUNG
            m.contains("huawei") || b.contains("huawei") -> OemType.HUAWEI
            m.contains("honor") || b.contains("honor") -> OemType.HONOR
            m.contains("xiaomi") || m.contains("redmi") || m.contains("poco") ||
                b.contains("xiaomi") || b.contains("redmi") || b.contains("poco") -> OemType.XIAOMI
            m.contains("oppo") || m.contains("realme") || m.contains("oneplus") -> OemType.OPPO_REALME_ONEPLUS
            m.contains("vivo") || m.contains("iqoo") -> OemType.VIVO
            m.contains("google") || b.contains("pixel") -> OemType.PIXEL
            m.contains("nothing") -> OemType.NOTHING
            m.contains("motorola") || m.contains("lenovo") -> OemType.MOTOROLA
            else -> OemType.OTHER
        }
    }

    fun getBatteryOptimizationIntents(context: Context): List<Intent> {
        val pkg = context.packageName
        val oem = detectOem()
        val intents = mutableListOf<Intent>()

        when (oem) {
            OemType.HUAWEI, OemType.HONOR -> {
                intents += Intent().setComponent(
                    ComponentName(
                        "com.huawei.systemmanager",
                        "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"
                    )
                )
                intents += Intent().setComponent(
                    ComponentName(
                        "com.huawei.systemmanager",
                        "com.huawei.systemmanager.optimize.process.ProtectActivity"
                    )
                )
                intents += Intent().setComponent(
                    ComponentName(
                        "com.huawei.systemmanager",
                        "com.huawei.systemmanager.appcontrol.activity.StartupAppControlActivity"
                    )
                )
            }
            OemType.XIAOMI -> {
                intents += Intent().setComponent(
                    ComponentName(
                        "com.miui.securitycenter",
                        "com.miui.permcenter.autostart.AutoStartManagementActivity"
                    )
                )
                intents += Intent("miui.intent.action.APP_PERM_EDITOR").apply {
                    putExtra("extra_pkgname", pkg)
                }
            }
            OemType.SAMSUNG -> {
                intents += Intent().setComponent(
                    ComponentName(
                        "com.samsung.android.lool",
                        "com.samsung.android.sm.battery.ui.BatteryActivity"
                    )
                )
                intents += Intent().setComponent(
                    ComponentName(
                        "com.samsung.android.lool",
                        "com.samsung.android.sm.ui.battery.BatteryActivity"
                    )
                )
            }
            OemType.OPPO_REALME_ONEPLUS -> {
                intents += Intent().setComponent(
                    ComponentName(
                        "com.coloros.safecenter",
                        "com.coloros.safecenter.permission.startup.StartupAppListActivity"
                    )
                )
                intents += Intent().setComponent(
                    ComponentName(
                        "com.oneplus.security",
                        "com.oneplus.security.chainlaunch.view.ChainLaunchAppListActivity"
                    )
                )
            }
            OemType.VIVO -> {
                intents += Intent().setComponent(
                    ComponentName(
                        "com.vivo.permissionmanager",
                        "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"
                    )
                )
            }
            else -> Unit
        }

        // Standard AOSP fallbacks (works on Samsung, Huawei EMUI/HarmonyOS, Pixel, etc.)
        intents += Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:$pkg")
        }
        intents += Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        intents += Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$pkg")
        }
        return intents
    }

    fun openBatterySettings(context: Context): Boolean {
        for (intent in getBatteryOptimizationIntents(context)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                if (intent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(intent)
                    return true
                }
            } catch (_: Throwable) {
                // Try next OEM/AOSP fallback
            }
        }
        return false
    }

    fun openAccessibilitySettings(context: Context): Boolean {
        return tryStart(context, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    fun openNotificationListenerSettings(context: Context): Boolean {
        return tryStart(context, Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
    }

    fun openOverlayPermissionSettings(context: Context): Boolean {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        )
        return tryStart(context, intent) || tryStart(context, Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
    }

    fun openAppDetailsSettings(context: Context): Boolean {
        return tryStart(
            context,
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
            }
        )
    }

    private fun tryStart(context: Context, intent: Intent): Boolean {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            true
        } catch (_: Throwable) {
            false
        }
    }
}
