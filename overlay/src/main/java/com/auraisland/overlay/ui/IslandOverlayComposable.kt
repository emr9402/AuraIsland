package com.auraisland.overlay.ui

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraisland.core.cache.BitmapLruCache
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.GestureAction
import com.auraisland.core.model.GestureType
import com.auraisland.core.model.IslandMode
import com.auraisland.core.model.IslandUiState
import com.auraisland.core.model.LiveActivity
import com.auraisland.core.model.QuickToolType
import com.auraisland.core.model.RingerState
import com.auraisland.core.state.IslandStateEngine
import com.auraisland.core.timer.StopwatchTimerController
import com.auraisland.media.MediaSessionMonitor
import com.auraisland.notifications.NotificationActionRegistry
import com.auraisland.overlay.GestureActionExecutor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.max

@Composable
fun IslandOverlayRoot(
    stateEngine: IslandStateEngine,
    settingsFlow: StateFlow<AuraSettings>,
    bitmapCache: BitmapLruCache,
    mediaMonitor: MediaSessionMonitor,
    notificationActions: NotificationActionRegistry,
    gestureExecutor: GestureActionExecutor,
    stopwatchController: StopwatchTimerController
) {
    val uiState by stateEngine.uiState.collectAsState()
    val settings by settingsFlow.collectAsState()

    if (!settings.enabled || !uiState.isScreenOn || uiState.isFullscreenSuppressed) return
    if (uiState.mode == IslandMode.IDLE && settings.hideWhenIdle) return

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = settings.offsetYDp.dp.coerceAtLeast(0.dp)),
        contentAlignment = Alignment.TopCenter
    ) {
        DynamicIslandView(
            uiState = uiState,
            settings = settings,
            bitmapCache = bitmapCache,
            onGesture = { gestureType ->
                val action = settings.gestures[gestureType] ?: GestureAction.NONE
                val pkg = settings.gestureLaunchPackages[gestureType]
                gestureExecutor.execute(action, pkg)
            },
            onSwapMinimal = { stateEngine.swapPrimaryAndSecondary() },
            onCollapse = { stateEngine.collapse() },
            onDismiss = { id -> stateEngine.dismissActivity(id) },
            onMediaPlayPause = { mediaMonitor.playPause() },
            onMediaPrev = { mediaMonitor.skipPrevious() },
            onMediaNext = { mediaMonitor.skipNext() },
            onMediaSeek = { ms -> mediaMonitor.seekTo(ms) },
            onOpenMediaApp = { mediaMonitor.openCurrentMediaApp(); stateEngine.collapse() },
            onOpenNotification = { key -> notificationActions.openContent(key); stateEngine.collapse() },
            onNotificationAction = { key, idx -> notificationActions.triggerAction(key, idx); stateEngine.collapse() },
            onAnswerCall = { key -> notificationActions.answerCall(key); stateEngine.collapse() },
            onDeclineCall = { key -> notificationActions.declineCall(key); stateEngine.collapse() },
            onToggleStopwatch = { stopwatchController.toggleStopwatch() },
            onResetStopwatch = { stopwatchController.resetStopwatch() },
            onToggleTimer = { stopwatchController.toggleTimerPause() },
            onResetTimer = { stopwatchController.resetTimer() },
            onQuickToolClick = { tool ->
                when (tool) {
                    QuickToolType.FLASHLIGHT -> gestureExecutor.toggleFlashlight()
                    QuickToolType.CAMERA -> gestureExecutor.openCamera()
                    QuickToolType.STOPWATCH -> stopwatchController.toggleStopwatch()
                    QuickToolType.RINGER_MODE -> gestureExecutor.cycleRingerMode()
                    QuickToolType.CALCULATOR -> gestureExecutor.openCalculator()
                    QuickToolType.NOTES -> gestureExecutor.openNotes()
                    QuickToolType.SCREENSHOT -> gestureExecutor.execute(GestureAction.TAKE_SCREENSHOT)
                }
            },
            onLaunchApp = { pkg -> gestureExecutor.launchApp(pkg) },
            modifier = Modifier.offset(x = settings.offsetXDp.dp)
        )
    }
}

@Composable
fun DynamicIslandView(
    uiState: IslandUiState,
    settings: AuraSettings,
    bitmapCache: BitmapLruCache? = null,
    onGesture: (GestureType) -> Unit = {},
    onSwapMinimal: () -> Unit = {},
    onCollapse: () -> Unit = {},
    onDismiss: (String) -> Unit = {},
    onMediaPlayPause: () -> Unit = {},
    onMediaPrev: () -> Unit = {},
    onMediaNext: () -> Unit = {},
    onMediaSeek: (Long) -> Unit = {},
    onOpenMediaApp: () -> Unit = {},
    onOpenNotification: (String) -> Unit = {},
    onNotificationAction: (String, Int) -> Unit = { _, _ -> },
    onAnswerCall: (String) -> Unit = {},
    onDeclineCall: (String) -> Unit = {},
    onToggleStopwatch: () -> Unit = {},
    onResetStopwatch: () -> Unit = {},
    onToggleTimer: () -> Unit = {},
    onResetTimer: () -> Unit = {},
    onQuickToolClick: (QuickToolType) -> Unit = {},
    onLaunchApp: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val primary = uiState.primaryActivity
    val secondary = uiState.secondaryActivity
    val mode = uiState.mode
    val isAnimating = uiState.shouldAnimate

    val dpSpring: SpringSpec<Dp> = remember(settings.animationSpeed, settings.bounciness) {
        spring(
            dampingRatio = settings.animationSpeed.dampingRatio(settings.bounciness),
            stiffness = settings.animationSpeed.stiffness
        )
    }

    val targetWidth: Dp = when (mode) {
        IslandMode.IDLE -> settings.compactWidthDp.dp
        IslandMode.COMPACT -> max(settings.compactWidthDp, 186f).dp
        IslandMode.MINIMAL -> max(settings.compactWidthDp, 168f).dp
        IslandMode.EXPANDED -> when (primary) {
            is LiveActivity.QuickDockActivity -> 358.dp
            is LiveActivity.MediaActivity -> 354.dp
            is LiveActivity.NotificationActivity -> 354.dp
            is LiveActivity.CallActivity -> 350.dp
            else -> 336.dp
        }
    }

    val targetHeight: Dp = when (mode) {
        IslandMode.IDLE -> settings.compactHeightDp.dp
        IslandMode.COMPACT -> max(settings.compactHeightDp, 38f).dp
        IslandMode.MINIMAL -> max(settings.compactHeightDp, 38f).dp
        IslandMode.EXPANDED -> when (primary) {
            is LiveActivity.QuickDockActivity -> 196.dp
            is LiveActivity.MediaActivity -> 178.dp
            is LiveActivity.NotificationActivity -> 142.dp
            is LiveActivity.CallActivity -> 118.dp
            is LiveActivity.ChargingActivity -> 108.dp
            is LiveActivity.StopwatchActivity, is LiveActivity.TimerActivity -> 116.dp
            else -> 96.dp
        }
    }

    val targetCorner: Dp = when (mode) {
        IslandMode.EXPANDED -> 34.dp
        else -> settings.cornerRadiusDp.dp.coerceIn(16.dp, 30.dp)
    }

    val animWidth by animateDpAsState(targetValue = targetWidth, animationSpec = dpSpring, label = "island_w")
    val animHeight by animateDpAsState(targetValue = targetHeight, animationSpec = dpSpring, label = "island_h")
    val animCorner by animateDpAsState(targetValue = targetCorner, animationSpec = dpSpring, label = "island_r")

    val accentColor = Color(primary?.accentColorArgb ?: settings.tintColorArgb)

    var cumulativeDrag by remember { mutableFloatStateOf(0f) }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IslandSurface(
            settings = settings,
            accentColor = accentColor,
            cornerRadius = animCorner,
            hasActiveContent = primary != null,
            isAnimating = isAnimating,
            modifier = Modifier
                .size(width = animWidth, height = animHeight)
                .pointerInput(settings.gestures) {
                    detectTapGestures(
                        onTap = { onGesture(GestureType.SINGLE_TAP) },
                        onDoubleTap = { onGesture(GestureType.DOUBLE_TAP) },
                        onLongPress = { onGesture(GestureType.LONG_PRESS) }
                    )
                }
                .pointerInput(settings.gestures) {
                    detectHorizontalDragGestures(
                        onDragStart = { cumulativeDrag = 0f },
                        onDragEnd = {
                            if (cumulativeDrag < -48f) {
                                onGesture(GestureType.SWIPE_LEFT)
                            } else if (cumulativeDrag > 48f) {
                                onGesture(GestureType.SWIPE_RIGHT)
                            }
                            cumulativeDrag = 0f
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            cumulativeDrag += dragAmount
                        }
                    )
                }
        ) {
            AnimatedContent(
                targetState = Pair(mode, primary),
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "island_content"
            ) { (currentMode, activity) ->
                when {
                    currentMode == IslandMode.IDLE || activity == null -> {
                        Box(modifier = Modifier.size(width = animWidth, height = animHeight))
                    }
                    currentMode == IslandMode.EXPANDED -> {
                        ExpandedContent(
                            activity = activity,
                            settings = settings,
                            uiState = uiState,
                            bitmapCache = bitmapCache,
                            isAnimating = isAnimating,
                            onCollapse = onCollapse,
                            onDismiss = onDismiss,
                            onMediaPlayPause = onMediaPlayPause,
                            onMediaPrev = onMediaPrev,
                            onMediaNext = onMediaNext,
                            onMediaSeek = onMediaSeek,
                            onOpenMediaApp = onOpenMediaApp,
                            onOpenNotification = onOpenNotification,
                            onNotificationAction = onNotificationAction,
                            onAnswerCall = onAnswerCall,
                            onDeclineCall = onDeclineCall,
                            onToggleStopwatch = onToggleStopwatch,
                            onResetStopwatch = onResetStopwatch,
                            onToggleTimer = onToggleTimer,
                            onResetTimer = onResetTimer,
                            onQuickToolClick = onQuickToolClick,
                            onLaunchApp = onLaunchApp
                        )
                    }
                    else -> {
                        CompactContent(
                            activity = activity,
                            settings = settings,
                            bitmapCache = bitmapCache,
                            isAnimating = isAnimating
                        )
                    }
                }
            }
        }

        // Minimal / Dual-Activity detached bubble
        if (mode == IslandMode.MINIMAL && secondary != null) {
            val bubbleSize = max(settings.compactHeightDp, 38f).dp
            val secColor = Color(secondary.accentColorArgb)
            IslandSurface(
                settings = settings,
                accentColor = secColor,
                cornerRadius = bubbleSize / 2f,
                hasActiveContent = true,
                isAnimating = isAnimating,
                modifier = Modifier
                    .size(bubbleSize)
                    .clickable { onSwapMinimal() }
            ) {
                Box(
                    modifier = Modifier.size(bubbleSize),
                    contentAlignment = Alignment.Center
                ) {
                    SecondaryBubbleIcon(
                        activity = secondary,
                        bitmapCache = bitmapCache,
                        accentColor = secColor,
                        isAnimating = isAnimating
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactContent(
    activity: LiveActivity,
    settings: AuraSettings,
    bitmapCache: BitmapLruCache?,
    isAnimating: Boolean
) {
    val accent = Color(activity.accentColorArgb)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        when (activity) {
            is LiveActivity.MediaActivity -> {
                val artBitmap = bitmapCache?.get(activity.albumArtKey)
                AvatarOrBadge(
                    bitmap = artBitmap,
                    fallbackIcon = Icons.Rounded.MusicNote,
                    tint = accent,
                    size = 24.dp,
                    cornerRadius = 6.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = activity.title,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                AudioVisualizer(
                    isPlaying = activity.isPlaying && isAnimating,
                    accentColor = accent,
                    barCount = 5,
                    modifier = Modifier
                        .width(24.dp)
                        .height(16.dp)
                )
            }
            is LiveActivity.ChargingActivity -> {
                Icon(
                    imageVector = Icons.Rounded.BatteryChargingFull,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "${activity.level}%",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
                ChargingIndicatorCanvas(
                    level = activity.level,
                    style = settings.chargingAnimationStyle,
                    accentColor = accent,
                    isCharging = activity.isCharging,
                    isAnimating = isAnimating,
                    modifier = Modifier
                        .width(34.dp)
                        .height(16.dp)
                )
            }
            is LiveActivity.NotificationActivity -> {
                val avatarBmp = if (settings.showAvatars) {
                    bitmapCache?.get(activity.avatarKey) ?: bitmapCache?.get(activity.appIconKey)
                } else {
                    bitmapCache?.get(activity.appIconKey)
                }
                AvatarOrBadge(
                    bitmap = avatarBmp,
                    fallbackIcon = Icons.Rounded.Notifications,
                    tint = accent,
                    size = 24.dp,
                    cornerRadius = 12.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = activity.senderName ?: activity.groupName ?: activity.appName,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(accent, CircleShape)
                )
            }
            is LiveActivity.CallActivity -> {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = activity.callerName,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                LiveElapsedText(
                    startedAtElapsedMs = activity.startedAtElapsedMs,
                    baseMs = 0L,
                    isRunning = !activity.isIncoming && isAnimating,
                    color = accent
                )
            }
            is LiveActivity.StopwatchActivity -> {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Kronometre",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 11.sp,
                    modifier = Modifier.weight(1f)
                )
                LiveElapsedText(
                    startedAtElapsedMs = activity.startedAtElapsedMs,
                    baseMs = activity.accumulatedMs,
                    isRunning = activity.isRunning && isAnimating,
                    color = accent
                )
            }
            is LiveActivity.TimerActivity -> {
                Icon(
                    imageVector = Icons.Rounded.Timer,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = activity.label,
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                LiveCountdownText(
                    endAtElapsedMs = activity.endAtElapsedMs,
                    pausedRemainingMs = activity.remainingMsWhenPaused,
                    isRunning = activity.isRunning && isAnimating,
                    color = accent
                )
            }
            is LiveActivity.BluetoothActivity -> {
                Icon(
                    imageVector = Icons.Rounded.Bluetooth,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = activity.deviceName,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                activity.batteryLevel?.let {
                    Text(
                        text = "$it%",
                        color = accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            is LiveActivity.RingerModeActivity -> {
                val (icon, label) = when (activity.mode) {
                    RingerState.SILENT -> Icons.Rounded.NotificationsOff to "Sessiz"
                    RingerState.VIBRATE -> Icons.Rounded.Vibration to "Titreşim"
                    RingerState.NORMAL -> Icons.Rounded.VolumeUp to "Zil Açık"
                }
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            is LiveActivity.QuickDockActivity -> {
                Icon(Icons.Rounded.Apps, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Hızlı Dock", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SecondaryBubbleIcon(
    activity: LiveActivity,
    bitmapCache: BitmapLruCache?,
    accentColor: Color,
    isAnimating: Boolean
) {
    when (activity) {
        is LiveActivity.MediaActivity -> {
            val bmp = bitmapCache?.get(activity.albumArtKey)
            if (bmp != null) {
                AvatarOrBadge(bmp, Icons.Rounded.MusicNote, accentColor, 26.dp, 13.dp)
            } else {
                AudioVisualizer(
                    isPlaying = activity.isPlaying && isAnimating,
                    accentColor = accentColor,
                    barCount = 3,
                    modifier = Modifier.size(width = 18.dp, height = 14.dp)
                )
            }
        }
        is LiveActivity.ChargingActivity -> Icon(Icons.Rounded.BatteryChargingFull, null, tint = accentColor, modifier = Modifier.size(20.dp))
        is LiveActivity.TimerActivity, is LiveActivity.StopwatchActivity -> Icon(Icons.Rounded.Timer, null, tint = accentColor, modifier = Modifier.size(20.dp))
        is LiveActivity.CallActivity -> Icon(Icons.Rounded.Call, null, tint = accentColor, modifier = Modifier.size(20.dp))
        else -> Icon(Icons.Rounded.Notifications, null, tint = accentColor, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun ExpandedContent(
    activity: LiveActivity,
    settings: AuraSettings,
    uiState: IslandUiState,
    bitmapCache: BitmapLruCache?,
    isAnimating: Boolean,
    onCollapse: () -> Unit,
    onDismiss: (String) -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaSeek: (Long) -> Unit,
    onOpenMediaApp: () -> Unit,
    onOpenNotification: (String) -> Unit,
    onNotificationAction: (String, Int) -> Unit,
    onAnswerCall: (String) -> Unit,
    onDeclineCall: (String) -> Unit,
    onToggleStopwatch: () -> Unit,
    onResetStopwatch: () -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onQuickToolClick: (QuickToolType) -> Unit,
    onLaunchApp: (String) -> Unit
) {
    val accent = Color(activity.accentColorArgb)

    when (activity) {
        is LiveActivity.MediaActivity -> ExpandedMediaView(
            activity = activity,
            bitmapCache = bitmapCache,
            accent = accent,
            isAnimating = isAnimating,
            onOpenApp = onOpenMediaApp,
            onPlayPause = onMediaPlayPause,
            onPrev = onMediaPrev,
            onNext = onMediaNext,
            onSeek = onMediaSeek
        )
        is LiveActivity.NotificationActivity -> ExpandedNotificationView(
            activity = activity,
            settings = settings,
            bitmapCache = bitmapCache,
            accent = accent,
            onOpen = { onOpenNotification(activity.key) },
            onAction = { idx -> onNotificationAction(activity.key, idx) },
            onDismiss = { onDismiss(activity.id) }
        )
        is LiveActivity.ChargingActivity -> ExpandedChargingView(
            activity = activity,
            style = settings.chargingAnimationStyle,
            accent = accent,
            isAnimating = isAnimating
        )
        is LiveActivity.CallActivity -> ExpandedCallView(
            activity = activity,
            bitmapCache = bitmapCache,
            accent = accent,
            isAnimating = isAnimating,
            onAnswer = { onAnswerCall(activity.key) },
            onDecline = { onDeclineCall(activity.key) }
        )
        is LiveActivity.StopwatchActivity -> ExpandedStopwatchView(
            activity = activity,
            accent = accent,
            isAnimating = isAnimating,
            onToggle = onToggleStopwatch,
            onReset = onResetStopwatch
        )
        is LiveActivity.TimerActivity -> ExpandedTimerView(
            activity = activity,
            accent = accent,
            isAnimating = isAnimating,
            onToggle = onToggleTimer,
            onReset = onResetTimer
        )
        is LiveActivity.QuickDockActivity -> ExpandedQuickDockView(
            settings = settings,
            uiState = uiState,
            onCollapse = onCollapse,
            onQuickToolClick = onQuickToolClick,
            onLaunchApp = onLaunchApp
        )
        is LiveActivity.BluetoothActivity -> Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(accent.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Bluetooth, null, tint = accent, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(activity.deviceName, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    if (activity.isConnected) "Bağlandı" else "Bağlantı kesildi",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 12.sp
                )
            }
            activity.batteryLevel?.let {
                Text("$it%", color = accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
        is LiveActivity.RingerModeActivity -> Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            val (icon, title) = when (activity.mode) {
                RingerState.SILENT -> Icons.Rounded.NotificationsOff to "Sessiz Mod"
                RingerState.VIBRATE -> Icons.Rounded.Vibration to "Titreşim Modu"
                RingerState.NORMAL -> Icons.Rounded.VolumeUp to "Zil Sesi Açık"
            }
            Icon(icon, null, tint = accent, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ExpandedMediaView(
    activity: LiveActivity.MediaActivity,
    bitmapCache: BitmapLruCache?,
    accent: Color,
    isAnimating: Boolean,
    onOpenApp: () -> Unit,
    onPlayPause: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit
) {
    var currentPos by remember(activity.positionMs, activity.positionUpdatedAtElapsedMs, activity.isPlaying) {
        mutableLongStateOf(activity.positionMs)
    }

    // Update seekbar progress smoothly ONLY while expanded & playing (stopped immediately on collapse/pause)
    LaunchedEffect(activity.isPlaying, isAnimating, activity.positionMs, activity.positionUpdatedAtElapsedMs) {
        while (activity.isPlaying && isAnimating && activity.durationMs > 0L) {
            val delta = (SystemClock.elapsedRealtime() - activity.positionUpdatedAtElapsedMs).coerceAtLeast(0L)
            currentPos = (activity.positionMs + delta).coerceIn(0L, activity.durationMs)
            delay(500L)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenApp() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarOrBadge(
                bitmap = bitmapCache?.get(activity.albumArtKey),
                fallbackIcon = Icons.Rounded.MusicNote,
                tint = accent,
                size = 54.dp,
                cornerRadius = 14.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activity.title,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = activity.artist,
                    color = Color.White.copy(alpha = 0.68f),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            AudioVisualizer(
                isPlaying = activity.isPlaying && isAnimating,
                accentColor = accent,
                barCount = 5,
                modifier = Modifier
                    .width(28.dp)
                    .height(22.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        val duration = activity.durationMs.coerceAtLeast(1L)
        Slider(
            value = (currentPos.toFloat() / duration.toFloat()).coerceIn(0f, 1f),
            onValueChange = { fraction -> currentPos = (fraction * duration).toLong() },
            onValueChangeFinished = { onSeek(currentPos) },
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.22f)
            ),
            modifier = Modifier.height(22.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(formatDuration(currentPos), color = Color.White.copy(alpha = 0.55f), fontSize = 10.sp)
            Text(formatDuration(activity.durationMs), color = Color.White.copy(alpha = 0.55f), fontSize = 10.sp)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrev) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Prev", tint = Color.White, modifier = Modifier.size(30.dp))
            }
            IconButton(
                onClick = onPlayPause,
                modifier = Modifier
                    .size(44.dp)
                    .background(accent.copy(alpha = 0.25f), CircleShape)
            ) {
                Icon(
                    imageVector = if (activity.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            IconButton(onClick = onNext) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(30.dp))
            }
        }
    }
}

@Composable
private fun ExpandedNotificationView(
    activity: LiveActivity.NotificationActivity,
    settings: AuraSettings,
    bitmapCache: BitmapLruCache?,
    accent: Color,
    onOpen: () -> Unit,
    onAction: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val avatarBmp = if (settings.showAvatars) {
        bitmapCache?.get(activity.avatarKey) ?: bitmapCache?.get(activity.appIconKey)
    } else {
        bitmapCache?.get(activity.appIconKey)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                AvatarOrBadge(
                    bitmap = avatarBmp,
                    fallbackIcon = Icons.Rounded.Notifications,
                    tint = accent,
                    size = 46.dp,
                    cornerRadius = 23.dp
                )
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .align(Alignment.BottomEnd)
                        .background(accent, CircleShape)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = buildString {
                        append(activity.senderName ?: activity.appName)
                        if (activity.isGroup && !activity.groupName.isNullOrBlank()) {
                            append(" · ")
                            append(activity.groupName)
                        }
                    },
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = activity.messageText,
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
            }
        }
        if (activity.actionLabels.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                activity.actionLabels.forEachIndexed { idx, label ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(accent.copy(alpha = 0.24f))
                            .clickable { onAction(idx) }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandedChargingView(
    activity: LiveActivity.ChargingActivity,
    style: com.auraisland.core.model.ChargingAnimationStyle,
    accent: Color,
    isAnimating: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = when {
                    activity.isLowBattery && !activity.isCharging -> "Düşük Pil Uyarısı"
                    activity.isFastCharging -> "Hızlı Şarj Oluyor"
                    activity.isCharging -> "Şarj Oluyor"
                    else -> "Pil Durumu"
                },
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "${activity.level}%",
                    color = accent,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                activity.estimatedWatts?.let { watts ->
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${watts}W",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
            }
        }

        ChargingIndicatorCanvas(
            level = activity.level,
            style = style,
            accentColor = accent,
            isCharging = activity.isCharging,
            isAnimating = isAnimating,
            modifier = Modifier
                .width(74.dp)
                .height(44.dp)
        )
    }
}

@Composable
private fun ExpandedCallView(
    activity: LiveActivity.CallActivity,
    bitmapCache: BitmapLruCache?,
    accent: Color,
    isAnimating: Boolean,
    onAnswer: () -> Unit,
    onDecline: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AvatarOrBadge(
            bitmap = bitmapCache?.get(activity.avatarKey),
            fallbackIcon = Icons.Rounded.Call,
            tint = accent,
            size = 48.dp,
            cornerRadius = 24.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(activity.callerName, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (activity.isIncoming) {
                Text(activity.subtitle, color = accent, fontSize = 12.sp)
            } else {
                LiveElapsedText(activity.startedAtElapsedMs, 0L, isAnimating, accent)
            }
        }
        if (activity.canDecline) {
            IconButton(
                onClick = onDecline,
                modifier = Modifier
                    .size(44.dp)
                    .background(Color(0xFFFF3B30), CircleShape)
            ) {
                Icon(Icons.Rounded.CallEnd, contentDescription = "Decline", tint = Color.White)
            }
        }
        if (activity.canAnswer) {
            Spacer(modifier = Modifier.width(10.dp))
            IconButton(
                onClick = onAnswer,
                modifier = Modifier
                    .size(44.dp)
                    .background(Color(0xFF34C759), CircleShape)
            ) {
                Icon(Icons.Rounded.Call, contentDescription = "Answer", tint = Color.White)
            }
        }
    }
}

@Composable
private fun ExpandedStopwatchView(
    activity: LiveActivity.StopwatchActivity,
    accent: Color,
    isAnimating: Boolean,
    onToggle: () -> Unit,
    onReset: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Kronometre", color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
            LiveElapsedText(
                startedAtElapsedMs = activity.startedAtElapsedMs,
                baseMs = activity.accumulatedMs,
                isRunning = activity.isRunning && isAnimating,
                color = accent,
                fontSizeSp = 28
            )
        }
        IconButton(
            onClick = onToggle,
            modifier = Modifier
                .size(44.dp)
                .background(accent.copy(alpha = 0.25f), CircleShape)
        ) {
            Icon(
                if (activity.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = "Start/Pause",
                tint = accent
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        IconButton(
            onClick = onReset,
            modifier = Modifier
                .size(44.dp)
                .background(Color.White.copy(alpha = 0.14f), CircleShape)
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = "Reset", tint = Color.White)
        }
    }
}

@Composable
private fun ExpandedTimerView(
    activity: LiveActivity.TimerActivity,
    accent: Color,
    isAnimating: Boolean,
    onToggle: () -> Unit,
    onReset: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(activity.label, color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp)
            LiveCountdownText(
                endAtElapsedMs = activity.endAtElapsedMs,
                pausedRemainingMs = activity.remainingMsWhenPaused,
                isRunning = activity.isRunning && isAnimating,
                color = accent,
                fontSizeSp = 28
            )
        }
        IconButton(
            onClick = onToggle,
            modifier = Modifier
                .size(44.dp)
                .background(accent.copy(alpha = 0.25f), CircleShape)
        ) {
            Icon(
                if (activity.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = "Pause/Resume",
                tint = accent
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        IconButton(
            onClick = onReset,
            modifier = Modifier
                .size(44.dp)
                .background(Color.White.copy(alpha = 0.14f), CircleShape)
        ) {
            Icon(Icons.Rounded.Close, contentDescription = "Stop", tint = Color.White)
        }
    }
}

@Composable
private fun ExpandedQuickDockView(
    settings: AuraSettings,
    uiState: IslandUiState,
    onCollapse: () -> Unit,
    onQuickToolClick: (QuickToolType) -> Unit,
    onLaunchApp: (String) -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Hızlı Dock", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            IconButton(onClick = onCollapse, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White.copy(alpha = 0.65f), modifier = Modifier.size(18.dp))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        // Quick Tools row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            settings.quickDockTools.forEach { tool ->
                val isActive = when (tool) {
                    QuickToolType.FLASHLIGHT -> uiState.isTorchOn
                    QuickToolType.RINGER_MODE -> uiState.ringerState == RingerState.SILENT
                    else -> false
                }
                val (icon, label, color) = when (tool) {
                    QuickToolType.FLASHLIGHT -> Triple(Icons.Rounded.FlashlightOn, "Fener", Color(0xFFFFD60A))
                    QuickToolType.CAMERA -> Triple(Icons.Rounded.CameraAlt, "Kamera", Color(0xFF0A84FF))
                    QuickToolType.STOPWATCH -> Triple(Icons.Rounded.Timer, "Sayaç", Color(0xFFFF9F0A))
                    QuickToolType.RINGER_MODE -> Triple(
                        if (uiState.ringerState == RingerState.SILENT) Icons.Rounded.NotificationsOff else Icons.Rounded.VolumeUp,
                        "Ses",
                        Color(0xFFFF453A)
                    )
                    QuickToolType.CALCULATOR -> Triple(Icons.Rounded.Calculate, "Hesap", Color(0xFF30D158))
                    QuickToolType.NOTES -> Triple(Icons.Rounded.Description, "Not", Color(0xFFBF5AF2))
                    QuickToolType.SCREENSHOT -> Triple(Icons.Rounded.Screenshot, "Ekran", Color(0xFF64D2FF))
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onQuickToolClick(tool) }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                if (isActive) color else color.copy(alpha = 0.22f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            icon,
                            contentDescription = label,
                            tint = if (isActive) Color.Black else color,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // User-selected pinned apps row
        if (settings.quickDockApps.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                settings.quickDockApps.forEach { pkg ->
                    val label = remember(pkg) {
                        try {
                            val info = context.packageManager.getApplicationInfo(pkg, 0)
                            context.packageManager.getApplicationLabel(info).toString()
                        } catch (_: Throwable) {
                            pkg.substringAfterLast('.')
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable { onLaunchApp(pkg) }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                    }
                }
            }
        } else {
            Text(
                text = "Ayarlar > Jestler ve Hızlı Dock bölümünden uygulama ekleyebilirsiniz.",
                color = Color.White.copy(alpha = 0.52f),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AvatarOrBadge(
    bitmap: Bitmap?,
    fallbackIcon: ImageVector,
    tint: Color,
    size: Dp,
    cornerRadius: Dp
) {
    val shape = RoundedCornerShape(cornerRadius)
    if (bitmap != null && !bitmap.isRecycled) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(shape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .background(tint.copy(alpha = 0.24f), shape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = fallbackIcon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(size * 0.55f)
            )
        }
    }
}

@Composable
private fun LiveElapsedText(
    startedAtElapsedMs: Long,
    baseMs: Long,
    isRunning: Boolean,
    color: Color,
    fontSizeSp: Int = 12
) {
    var displayMs by remember(startedAtElapsedMs, baseMs, isRunning) {
        mutableLongStateOf(
            if (isRunning) baseMs + (SystemClock.elapsedRealtime() - startedAtElapsedMs).coerceAtLeast(0L)
            else baseMs
        )
    }
    LaunchedEffect(startedAtElapsedMs, baseMs, isRunning) {
        while (isRunning) {
            displayMs = baseMs + (SystemClock.elapsedRealtime() - startedAtElapsedMs).coerceAtLeast(0L)
            delay(1000L)
        }
    }
    Text(
        text = formatDuration(displayMs),
        color = color,
        fontSize = fontSizeSp.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace
    )
}

@Composable
private fun LiveCountdownText(
    endAtElapsedMs: Long,
    pausedRemainingMs: Long,
    isRunning: Boolean,
    color: Color,
    fontSizeSp: Int = 12
) {
    var remainingMs by remember(endAtElapsedMs, pausedRemainingMs, isRunning) {
        mutableLongStateOf(
            if (isRunning) (endAtElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
            else pausedRemainingMs
        )
    }
    LaunchedEffect(endAtElapsedMs, pausedRemainingMs, isRunning) {
        while (isRunning) {
            remainingMs = (endAtElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
            delay(500L)
        }
    }
    Text(
        text = formatDuration(remainingMs),
        color = color,
        fontSize = fontSizeSp.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = FontFamily.Monospace
    )
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}
