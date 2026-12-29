package com.auraisland.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.LayersClear
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraisland.core.model.AnimationSpeed
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.GestureAction
import com.auraisland.core.model.SpringFlexibility
import com.auraisland.ui.components.CupertinoDivider
import com.auraisland.ui.components.CupertinoGroupedSection
import com.auraisland.ui.components.CupertinoScaffold
import com.auraisland.ui.components.CupertinoSearchCircleButton
import com.auraisland.ui.components.CupertinoSegmentedControl
import com.auraisland.ui.components.CupertinoSettingRow
import com.auraisland.ui.components.CupertinoSwitchRow
import com.auraisland.ui.theme.CupertinoTheme

@Composable
fun BehaviorTabScreen(
    settings: AuraSettings,
    isTurkish: Boolean,
    onOpenSearch: () -> Unit,
    onUpdate: ((AuraSettings) -> AuraSettings) -> Unit,
    onTestAnimation: () -> Unit
) {
    val c = CupertinoTheme.colors

    CupertinoScaffold(
        title = if (isTurkish) "Davranış" else "Behavior",
        subtitle = if (isTurkish) "Animasyon fiziği, kısayollar ve çakışma kuralları" else "Spring physics, shortcuts & suppression rules",
        trailingAction = { CupertinoSearchCircleButton(onClick = onOpenSearch) }
    ) {
        CupertinoGroupedSection(header = if (isTurkish) "Animasyon" else "Animation") {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Text(if (isTurkish) "Hız" else "Speed", color = c.secondaryLabel, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(6.dp))
                CupertinoSegmentedControl(
                    items = AnimationSpeed.entries,
                    selectedItem = settings.animationSpeed,
                    labelProvider = {
                        when (it) {
                            AnimationSpeed.SLOW_FLUID -> if (isTurkish) "Sakin" else "Calm"
                            AnimationSpeed.BALANCED -> "Normal"
                            AnimationSpeed.FAST -> if (isTurkish) "Hızlı" else "Fast"
                        }
                    },
                    onItemSelected = { speed -> onUpdate { it.copy(animationSpeed = speed) } }
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(if (isTurkish) "Esneklik" else "Flexibility", color = c.secondaryLabel, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(6.dp))
                CupertinoSegmentedControl(
                    items = SpringFlexibility.entries,
                    selectedItem = settings.springFlexibility,
                    labelProvider = {
                        when (it) {
                            SpringFlexibility.SIMPLE -> if (isTurkish) "Sade" else "Simple"
                            SpringFlexibility.NORMAL -> "Normal"
                            SpringFlexibility.ELASTIC -> if (isTurkish) "Esnek" else "Elastic"
                        }
                    },
                    onItemSelected = { flex -> onUpdate { it.copy(springFlexibility = flex) } }
                )
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(c.blue)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onTestAnimation
                        )
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (isTurkish) "Dene" else "Test Animation", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Açık Kart Otomatik Küçül" else "Auto-Collapse Expanded Card",
            footer = if (isTurkish) "Karta dokunulduğunda sayaç sıfırlanır." else "Touching the expanded card resets the timer."
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                CupertinoSegmentedControl(
                    items = listOf(0, 4, 6, 10),
                    selectedItem = settings.autoCollapseSeconds,
                    labelProvider = { if (it == 0) (if (isTurkish) "Kapalı" else "Off") else "$it sn" },
                    onItemSelected = { sec -> onUpdate { it.copy(autoCollapseSeconds = sec) } }
                )
            }
        }

        CupertinoGroupedSection(header = if (isTurkish) "Genel" else "General") {
            CupertinoSwitchRow(
                title = if (isTurkish) "Titreşim" else "Haptic Feedback",
                checked = settings.hapticsEnabled,
                onCheckedChange = { on -> onUpdate { it.copy(hapticsEnabled = on) } },
                icon = Icons.Rounded.Vibration,
                iconColor = c.purple
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "Basılı Tutunca Titret" else "Vibrate on Long Press",
                checked = settings.vibrateOnLongPress,
                onCheckedChange = { on -> onUpdate { it.copy(vibrateOnLongPress = on) } },
                icon = Icons.Rounded.TouchApp,
                iconColor = c.orange
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "Boştayken Dokununca Tepki Ver" else "React on Idle Tap",
                checked = settings.idleTouchReact,
                onCheckedChange = { on -> onUpdate { it.copy(idleTouchReact = on) } },
                icon = Icons.Rounded.Bolt,
                iconColor = c.green
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "Kilit Ekranında Göster" else "Show on Lock Screen",
                subtitle = if (isTurkish) "Bildirimler ve yüz tanıma animasyonu dahil" else "Includes notifications & Face ID animation",
                checked = settings.showOnLockScreen,
                onCheckedChange = { on -> onUpdate { it.copy(showOnLockScreen = on) } },
                icon = Icons.Rounded.Lock,
                iconColor = c.blue
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "Tam Ekranda / Oyunda Gizle" else "Hide in Fullscreen / Games",
                checked = settings.hideInFullscreen,
                onCheckedChange = { on -> onUpdate { it.copy(hideInFullscreen = on) } },
                icon = Icons.Rounded.Fullscreen,
                iconColor = c.indigo
            )
        }

        CupertinoGroupedSection(header = if (isTurkish) "Bildirim Paneli ve Çakışma" else "Shade & Live Chip Conflicts") {
            CupertinoSwitchRow(
                title = if (isTurkish) "Bildirim Paneli Açıkken Gizle" else "Hide When Notification Shade Open",
                checked = settings.hideWhenNotificationShadeOpen,
                onCheckedChange = { on -> onUpdate { it.copy(hideWhenNotificationShadeOpen = on) } },
                icon = Icons.Rounded.ViewAgenda,
                iconColor = c.teal
            )
            CupertinoDivider()
            CupertinoSwitchRow(
                title = if (isTurkish) "Now Bar / Canlı Çip Çıkınca Gizle" else "Hide on Now Bar / HyperIsland Chip",
                subtitle = if (isTurkish) "Samsung Now Bar / Xiaomi HyperIsland çakışmasını önler" else "Temporarily hides during system live chips",
                checked = settings.hideOnSystemLiveChip,
                onCheckedChange = { on -> onUpdate { it.copy(hideOnSystemLiveChip = on) } },
                icon = Icons.Rounded.LayersClear,
                iconColor = c.orange
            )
        }

        CupertinoGroupedSection(header = if (isTurkish) "Boşta Kısayollar" else "Idle Shortcuts") {
            IdleShortcutRow(
                title = if (isTurkish) "Çift Dokunuş" else "Double Tap",
                current = settings.idleDoubleTapAction,
                isTurkish = isTurkish,
                onSelect = { act -> onUpdate { it.copy(idleDoubleTapAction = act) } }
            )
            CupertinoDivider(startIndentDp = 14)
            IdleShortcutRow(
                title = if (isTurkish) "Basılı Tutma" else "Long Press",
                current = settings.idleLongPressAction,
                isTurkish = isTurkish,
                onSelect = { act -> onUpdate { it.copy(idleLongPressAction = act) } }
            )
        }

        CupertinoGroupedSection(
            header = if (isTurkish) "Deneysel" else "Experimental",
            footer = if (isTurkish) {
                "WhatsApp ve Telegram gibi mesaj kartlarının altında klavyeden doğrudan yanıt kutusu açılır (RemoteInput)."
            } else {
                "Adds an inline reply box inside messaging notification cards via RemoteInput."
            }
        ) {
            CupertinoSwitchRow(
                title = if (isTurkish) "Ada İçinde Hızlı Yanıt" else "Inline Quick Reply",
                checked = settings.enableInlineQuickReply,
                onCheckedChange = { on -> onUpdate { it.copy(enableInlineQuickReply = on) } },
                icon = Icons.AutoMirrored.Rounded.Reply,
                iconColor = c.green
            )
        }
    }
}

@Composable
private fun IdleShortcutRow(
    title: String,
    current: GestureAction,
    isTurkish: Boolean,
    onSelect: (GestureAction) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val options = listOf(
        GestureAction.OPEN_QUICK_DOCK,
        GestureAction.TOGGLE_FLASHLIGHT,
        GestureAction.OPEN_CAMERA,
        GestureAction.TOGGLE_STOPWATCH,
        GestureAction.TAKE_SCREENSHOT,
        GestureAction.LOCK_SCREEN,
        GestureAction.TOGGLE_RINGER_MODE,
        GestureAction.MEDIA_PLAY_PAUSE,
        GestureAction.NONE
    )
    Box {
        CupertinoSettingRow(
            title = title,
            valueText = shortActionLabel(current, isTurkish),
            onClick = { expanded = true }
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { act ->
                DropdownMenuItem(
                    text = { Text(shortActionLabel(act, isTurkish)) },
                    onClick = { expanded = false; onSelect(act) }
                )
            }
        }
    }
}

private fun shortActionLabel(action: GestureAction, tr: Boolean): String = when (action) {
    GestureAction.OPEN_QUICK_DOCK -> if (tr) "Hızlı Dock" else "Quick Dock"
    GestureAction.TOGGLE_FLASHLIGHT -> if (tr) "El Feneri" else "Flashlight"
    GestureAction.OPEN_CAMERA -> if (tr) "Kamera" else "Camera"
    GestureAction.TOGGLE_STOPWATCH -> if (tr) "Kronometre" else "Stopwatch"
    GestureAction.TAKE_SCREENSHOT -> if (tr) "Ekran Görüntüsü" else "Screenshot"
    GestureAction.LOCK_SCREEN -> if (tr) "Ekranı Kilitle" else "Lock Screen"
    GestureAction.TOGGLE_RINGER_MODE -> if (tr) "Sessiz / Zil" else "Ringer Mode"
    GestureAction.MEDIA_PLAY_PAUSE -> if (tr) "Oynat / Duraklat" else "Play / Pause"
    else -> if (tr) "Kapalı" else "None"
}
