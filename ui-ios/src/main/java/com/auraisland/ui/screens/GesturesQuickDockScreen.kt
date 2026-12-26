package com.auraisland.ui.screens

import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.GestureAction
import com.auraisland.core.model.GestureType
import com.auraisland.core.model.QuickToolType
import com.auraisland.ui.components.CupertinoDivider
import com.auraisland.ui.components.CupertinoGroupedSection
import com.auraisland.ui.components.CupertinoScaffold
import com.auraisland.ui.components.CupertinoSettingRow
import com.auraisland.ui.theme.CupertinoTheme

private data class LaunchableApp(val packageName: String, val label: String)

@Composable
fun GesturesQuickDockScreen(
    settings: AuraSettings,
    isTurkish: Boolean,
    onUpdate: ((AuraSettings) -> AuraSettings) -> Unit,
    onBack: () -> Unit
) {
    val c = CupertinoTheme.colors
    val context = LocalContext.current

    val installedApps = remember {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        try {
            context.packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
                .map { ri ->
                    LaunchableApp(
                        packageName = ri.activityInfo.packageName,
                        label = ri.loadLabel(context.packageManager).toString()
                    )
                }
                .distinctBy { it.packageName }
                .sortedBy { it.label.lowercase() }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    var showDockAppPicker by remember { mutableStateOf(false) }
    var launchAppTargetGesture by remember { mutableStateOf<GestureType?>(null) }

    CupertinoScaffold(
        title = if (isTurkish) "Jestler & Hızlı Dock" else "Gestures & Quick Dock",
        backLabel = if (isTurkish) "Ayarlar" else "Settings",
        onBack = onBack
    ) {
        CupertinoGroupedSection(
            header = if (isTurkish) "Dokunma ve Kaydırma Hareketleri" else "Tap & Swipe Gestures"
        ) {
            GestureType.entries.forEachIndexed { idx, gesture ->
                if (idx > 0) CupertinoDivider(startIndentDp = 14)
                var expanded by remember { mutableStateOf(false) }
                val currentAction = settings.gestures[gesture] ?: GestureAction.NONE
                val boundAppPkg = settings.gestureLaunchPackages[gesture]
                val actionLabel = if (currentAction == GestureAction.LAUNCH_APP && !boundAppPkg.isNullOrBlank()) {
                    installedApps.firstOrNull { it.packageName == boundAppPkg }?.label ?: boundAppPkg.substringAfterLast('.')
                } else {
                    gestureActionLabel(currentAction, isTurkish)
                }

                Box {
                    CupertinoSettingRow(
                        title = gestureTypeLabel(gesture, isTurkish),
                        valueText = actionLabel,
                        onClick = { expanded = true }
                    )
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        GestureAction.entries.forEach { action ->
                            DropdownMenuItem(
                                text = { Text(gestureActionLabel(action, isTurkish)) },
                                onClick = {
                                    expanded = false
                                    if (action == GestureAction.LAUNCH_APP) {
                                        launchAppTargetGesture = gesture
                                    } else {
                                        onUpdate {
                                            it.copy(gestures = it.gestures + (gesture to action))
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Hızlı Dock Araçları" else "Quick Dock Tools"
        ) {
            QuickToolType.entries.forEachIndexed { idx, tool ->
                if (idx > 0) CupertinoDivider(startIndentDp = 14)
                val enabled = settings.quickDockTools.contains(tool)
                CupertinoSettingRow(
                    title = quickToolLabel(tool, isTurkish),
                    showChevron = false,
                    onClick = {
                        onUpdate { s ->
                            val next = if (enabled) s.quickDockTools - tool else s.quickDockTools + tool
                            s.copy(quickDockTools = next)
                        }
                    },
                    trailing = {
                        if (enabled) {
                            Icon(Icons.Rounded.Check, null, tint = c.green, modifier = Modifier.size(20.dp))
                        }
                    }
                )
            }
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Hızlı Dock Uygulamaları (${settings.quickDockApps.size})" else "Quick Dock Apps (${settings.quickDockApps.size})",
            footer = if (isTurkish) {
                "Seçtiğiniz uygulamaları yukarı/aşağı oklarla sıralayabilirsiniz."
            } else {
                "Use arrows to reorder pinned apps inside Quick Dock."
            }
        ) {
            settings.quickDockApps.forEachIndexed { idx, pkg ->
                if (idx > 0) CupertinoDivider(startIndentDp = 14)
                val appLabel = installedApps.firstOrNull { it.packageName == pkg }?.label ?: pkg.substringAfterLast('.')
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(appLabel, color = c.label, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    if (idx > 0) {
                        IconButton(
                            onClick = {
                                onUpdate { s ->
                                    val list = s.quickDockApps.toMutableList()
                                    val tmp = list[idx - 1]; list[idx - 1] = list[idx]; list[idx] = tmp
                                    s.copy(quickDockApps = list)
                                }
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Rounded.ArrowUpward, null, tint = c.blue, modifier = Modifier.size(18.dp))
                        }
                    }
                    if (idx < settings.quickDockApps.lastIndex) {
                        IconButton(
                            onClick = {
                                onUpdate { s ->
                                    val list = s.quickDockApps.toMutableList()
                                    val tmp = list[idx + 1]; list[idx + 1] = list[idx]; list[idx] = tmp
                                    s.copy(quickDockApps = list)
                                }
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Rounded.ArrowDownward, null, tint = c.blue, modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(
                        onClick = {
                            onUpdate { s -> s.copy(quickDockApps = s.quickDockApps - pkg) }
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Rounded.Close, null, tint = c.red, modifier = Modifier.size(18.dp))
                    }
                }
            }

            if (settings.quickDockApps.isNotEmpty()) CupertinoDivider(startIndentDp = 14)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDockAppPicker = true }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.Add, null, tint = c.blue, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    if (isTurkish) "Uygulama Ekle" else "Add App",
                    color = c.blue,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    if (showDockAppPicker) {
        AppPickerDialog(
            title = if (isTurkish) "Quick Dock Uygulaması Seç" else "Select Quick Dock App",
            apps = installedApps,
            onDismiss = { showDockAppPicker = false },
            onSelect = { pkg ->
                onUpdate { s ->
                    if (s.quickDockApps.contains(pkg)) s else s.copy(quickDockApps = s.quickDockApps + pkg)
                }
                showDockAppPicker = false
            }
        )
    }

    launchAppTargetGesture?.let { targetGesture ->
        AppPickerDialog(
            title = if (isTurkish) "Başlatılacak Uygulama" else "App to Launch",
            apps = installedApps,
            onDismiss = { launchAppTargetGesture = null },
            onSelect = { pkg ->
                onUpdate { s ->
                    s.copy(
                        gestures = s.gestures + (targetGesture to GestureAction.LAUNCH_APP),
                        gestureLaunchPackages = s.gestureLaunchPackages + (targetGesture to pkg)
                    )
                }
                launchAppTargetGesture = null
            }
        )
    }
}

@Composable
private fun AppPickerDialog(
    title: String,
    apps: List<LaunchableApp>,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    val c = CupertinoTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (apps.isEmpty()) {
                    Text("Yüklü uygulama bulunamadı.", color = c.secondaryLabel)
                } else {
                    apps.take(40).forEach { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelect(app.packageName) }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(app.label, color = c.label, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Kapat")
            }
        }
    )
}

private fun gestureTypeLabel(type: GestureType, tr: Boolean): String = when (type) {
    GestureType.SINGLE_TAP -> if (tr) "Tek Tıklama" else "Single Tap"
    GestureType.DOUBLE_TAP -> if (tr) "Çift Tıklama" else "Double Tap"
    GestureType.LONG_PRESS -> if (tr) "Basılı Tutma" else "Long Press"
    GestureType.SWIPE_LEFT -> if (tr) "Sola Kaydırma" else "Swipe Left"
    GestureType.SWIPE_RIGHT -> if (tr) "Sağa Kaydırma" else "Swipe Right"
}

private fun gestureActionLabel(action: GestureAction, tr: Boolean): String = when (action) {
    GestureAction.EXPAND_ISLAND -> if (tr) "Adayı Genişlet / Daralt" else "Expand / Collapse Island"
    GestureAction.OPEN_QUICK_DOCK -> if (tr) "Hızlı Dock'u Aç" else "Open Quick Dock"
    GestureAction.TOGGLE_FLASHLIGHT -> if (tr) "El Fenerini Aç/Kapat" else "Toggle Flashlight"
    GestureAction.OPEN_CAMERA -> if (tr) "Kamerayı Aç" else "Open Camera"
    GestureAction.TOGGLE_STOPWATCH -> if (tr) "Kronometre Başlat/Durdur" else "Toggle Stopwatch"
    GestureAction.TAKE_SCREENSHOT -> if (tr) "Ekran Görüntüsü Al" else "Take Screenshot"
    GestureAction.LOCK_SCREEN -> if (tr) "Ekranı Kilitle" else "Lock Screen"
    GestureAction.TOGGLE_RINGER_MODE -> if (tr) "Sessiz / Zil Modu" else "Cycle Ringer Mode"
    GestureAction.MEDIA_PLAY_PAUSE -> if (tr) "Medya Oynat / Duraklat" else "Media Play / Pause"
    GestureAction.LAUNCH_APP -> if (tr) "Uygulama Başlat..." else "Launch App..."
    GestureAction.DISMISS_ACTIVITY -> if (tr) "Etkinliği Kapat" else "Dismiss Activity"
    GestureAction.NONE -> if (tr) "Yok" else "None"
}

private fun quickToolLabel(tool: QuickToolType, tr: Boolean): String = when (tool) {
    QuickToolType.FLASHLIGHT -> if (tr) "El Feneri" else "Flashlight"
    QuickToolType.CAMERA -> if (tr) "Kamera" else "Camera"
    QuickToolType.STOPWATCH -> if (tr) "Kronometre" else "Stopwatch"
    QuickToolType.RINGER_MODE -> if (tr) "Sessiz / Zil Modu" else "Ringer Mode"
    QuickToolType.CALCULATOR -> if (tr) "Hesap Makinesi" else "Calculator"
    QuickToolType.NOTES -> if (tr) "Notlar" else "Notes"
    QuickToolType.SCREENSHOT -> if (tr) "Ekran Görüntüsü" else "Screenshot"
}
