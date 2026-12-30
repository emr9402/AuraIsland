package com.auraisland.overlay.ui

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Screenshot
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.UTurnLeft
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.auraisland.core.animation.DropletPhysics
import com.auraisland.core.cache.BitmapLruCache
import com.auraisland.core.layout.CutoutSafeZones
import com.auraisland.core.layout.IslandLayoutMath
import com.auraisland.core.model.AnchorMode
import com.auraisland.core.model.AuraSettings
import com.auraisland.core.model.CardThemeStyle
import com.auraisland.core.model.CutoutPlacementMode
import com.auraisland.core.model.ExpansionLayoutStyle
import com.auraisland.core.model.FaceIdStatus
import com.auraisland.core.model.GestureAction
import com.auraisland.core.model.GestureType
import com.auraisland.core.model.IdleDisplayMode
import com.auraisland.core.model.IslandMode
import com.auraisland.core.model.IslandUiState
import com.auraisland.core.model.LiveActivity
import com.auraisland.core.model.NavDirection
import com.auraisland.core.model.QuickToolType
import com.auraisland.core.model.RingerState
import com.auraisland.core.state.IslandStateEngine
import com.auraisland.core.timer.StopwatchTimerController
import com.auraisland.media.MediaSessionMonitor
import com.auraisland.notifications.NotificationActionRegistry
import com.auraisland.overlay.GestureActionExecutor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max

private fun usesWrapContentHeight(activity: LiveActivity?): Boolean =
    activity is LiveActivity.NotificationActivity || activity is LiveActivity.RingerModeActivity

@Composable
fun IslandOverlayRoot(
    stateEngine: IslandStateEngine,
    settingsFlow: StateFlow<AuraSettings>,
    bitmapCache: BitmapLruCache,
    mediaMonitor: MediaSessionMonitor,
    notificationActions: NotificationActionRegistry,
    gestureExecutor: GestureActionExecutor,
    stopwatchController: StopwatchTimerController,
    onExpandedHeightMeasuredDp: (Float?) -> Unit = {}
) {
    val uiState by stateEngine.uiState.collectAsState()
    val settings by settingsFlow.collectAsState()
    val context = LocalContext.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp.coerceAtLeast(320)

    if (!settings.enabled || uiState.isSuppressed) return
    val idleOff = uiState.mode == IslandMode.IDLE && settings.idleDisplayMode == IdleDisplayMode.OFF
    if (idleOff && !settings.showAlignmentGuide) return

    CompositionLocalProvider(
        LocalTextStyle provides TextStyle(fontFamily = OverlayInterFontFamily)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent)
        ) {
            if (!idleOff) {
                DynamicIslandView(
                    uiState = uiState,
                    settings = settings,
                    bitmapCache = bitmapCache,
                    useScreenAbsolutePlacement = true,
                    onExpandedHeightMeasuredDp = onExpandedHeightMeasuredDp,
                    onGesture = { gestureType ->
                        val action = if (uiState.mode == IslandMode.IDLE) {
                            when (gestureType) {
                                GestureType.DOUBLE_TAP -> settings.idleDoubleTapAction
                                GestureType.LONG_PRESS -> settings.idleLongPressAction
                                GestureType.SINGLE_TAP -> {
                                    if (settings.idleTouchReact) stateEngine.triggerIdlePulse()
                                    GestureAction.NONE
                                }
                                else -> GestureAction.NONE
                            }
                        } else {
                            settings.gestures[gestureType] ?: GestureAction.NONE
                        }
                        val pkg = settings.gestureLaunchPackages[gestureType]
                        if (action != GestureAction.NONE) {
                            gestureExecutor.execute(action, pkg)
                        }
                    },
                    onInteraction = { stateEngine.resetAutoCollapseTimer() },
                    onCycleActivity = { delta -> stateEngine.cycleActivity(delta) },
                    onSelectActivity = { id -> stateEngine.selectActivity(id) },
                    onExpand = { stateEngine.expand() },
                    onCollapse = { stateEngine.collapse() },
                    onDismiss = { id -> stateEngine.dismissActivity(id) },
                    onMediaPlayPause = { mediaMonitor.playPause(); stateEngine.resetAutoCollapseTimer() },
                    onMediaPrev = { mediaMonitor.skipPrevious(); stateEngine.resetAutoCollapseTimer() },
                    onMediaNext = { mediaMonitor.skipNext(); stateEngine.resetAutoCollapseTimer() },
                    onMediaSeek = { ms -> mediaMonitor.seekTo(ms); stateEngine.resetAutoCollapseTimer() },
                    onOpenMediaApp = { mediaMonitor.openCurrentMediaApp(); stateEngine.collapse() },
                    onOpenAudioOutput = {
                        gestureExecutor.openAudioOutputPicker((uiState.primaryActivity as? LiveActivity.MediaActivity)?.packageName)
                        stateEngine.resetAutoCollapseTimer()
                    },
                    onOpenBatteryInfo = {
                        gestureExecutor.openBatteryInfo()
                        stateEngine.collapse()
                    },
                    onOpenNotification = { key -> notificationActions.openContent(key); stateEngine.collapse() },
                    onNotificationAction = { key, idx -> notificationActions.triggerAction(key, idx); stateEngine.collapse() },
                    onQuickReplySend = { key, reply ->
                        val sent = notificationActions.sendQuickReply(context, key, reply)
                        stateEngine.setInlineReplyFocused(false)
                        if (sent) stateEngine.collapse()
                    },
                    onReplyFocusChanged = { focused -> stateEngine.setInlineReplyFocused(focused) },
                    onAnswerCall = { key -> notificationActions.answerCall(key); stateEngine.collapse() },
                    onDeclineCall = { key -> notificationActions.declineCall(key); stateEngine.collapse() },
                    onToggleStopwatch = { stopwatchController.toggleStopwatch(); stateEngine.resetAutoCollapseTimer() },
                    onResetStopwatch = { stopwatchController.resetStopwatch() },
                    onToggleTimer = { stopwatchController.toggleTimerPause(); stateEngine.resetAutoCollapseTimer() },
                    onResetTimer = { stopwatchController.resetTimer() },
                    onSetTorchLevel = { lvl -> gestureExecutor.setTorchLevel(lvl); stateEngine.resetAutoCollapseTimer() },
                    onToggleRecordingPause = { stateEngine.toggleRecordingPause(SystemClock.elapsedRealtime()) },
                    onStopRecording = { stateEngine.stopRecording() },
                    onExitNavigation = { stateEngine.exitNavigation() },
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
                    onLaunchApp = { pkg -> gestureExecutor.launchApp(pkg) }
                )
            }

            if (settings.showAlignmentGuide) {
                CutoutAlignmentGuideOverlay(
                    settings = settings,
                    screenWidthDp = screenWidthDp.toFloat()
                )
            }
        }
    }
}

@Composable
private fun CutoutAlignmentGuideOverlay(
    settings: AuraSettings,
    screenWidthDp: Float
) {
    val rect = IslandLayoutMath.computeCutoutRectDp(settings, screenWidthDp)
    val guideColor = Color(0xFF30D158)
    Box(
        modifier = Modifier
            .offset(x = (rect.leftDp - 3f).coerceAtLeast(0f).dp, y = rect.topDp.dp)
            .size(width = (rect.widthDp + 6f).dp, height = (rect.heightDp + 4f).dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 1.8.dp.toPx()
            val inset = strokePx / 2f
            val cr = CornerRadius(size.minDimension / 2f, size.minDimension / 2f)
            drawRoundRect(
                color = guideColor.copy(alpha = 0.25f),
                topLeft = Offset(0f, 0f),
                size = size,
                cornerRadius = cr,
                style = Stroke(width = 4.dp.toPx())
            )
            drawRoundRect(
                color = guideColor,
                topLeft = Offset(inset, inset),
                size = Size(size.width - strokePx, size.height - strokePx),
                cornerRadius = cr,
                style = Stroke(width = strokePx)
            )
            val cx = size.width / 2f
            val cy = size.height / 2f
            drawLine(guideColor.copy(alpha = 0.65f), Offset(cx, 0f), Offset(cx, 5.dp.toPx()), strokeWidth = 1.dp.toPx())
            drawLine(guideColor.copy(alpha = 0.65f), Offset(cx, size.height - 5.dp.toPx()), Offset(cx, size.height), strokeWidth = 1.dp.toPx())
            drawLine(guideColor.copy(alpha = 0.65f), Offset(0f, cy), Offset(5.dp.toPx(), cy), strokeWidth = 1.dp.toPx())
            drawLine(guideColor.copy(alpha = 0.65f), Offset(size.width - 5.dp.toPx(), cy), Offset(size.width, cy), strokeWidth = 1.dp.toPx())
        }
    }
}

@Composable
fun DynamicIslandView(
    uiState: IslandUiState,
    settings: AuraSettings,
    bitmapCache: BitmapLruCache? = null,
    useScreenAbsolutePlacement: Boolean = false,
    onExpandedHeightMeasuredDp: (Float?) -> Unit = {},
    onGesture: (GestureType) -> Unit = {},
    onInteraction: () -> Unit = {},
    onCycleActivity: (Int) -> Unit = {},
    onSelectActivity: (String) -> Unit = {},
    onExpand: () -> Unit = {},
    onCollapse: () -> Unit = {},
    onDismiss: (String) -> Unit = {},
    onMediaPlayPause: () -> Unit = {},
    onMediaPrev: () -> Unit = {},
    onMediaNext: () -> Unit = {},
    onMediaSeek: (Long) -> Unit = {},
    onOpenMediaApp: () -> Unit = {},
    onOpenAudioOutput: () -> Unit = {},
    onOpenBatteryInfo: () -> Unit = {},
    onOpenNotification: (String) -> Unit = {},
    onNotificationAction: (String, Int) -> Unit = { _, _ -> },
    onQuickReplySend: (String, String) -> Unit = { _, _ -> },
    onReplyFocusChanged: (Boolean) -> Unit = {},
    onAnswerCall: (String) -> Unit = {},
    onDeclineCall: (String) -> Unit = {},
    onToggleStopwatch: () -> Unit = {},
    onResetStopwatch: () -> Unit = {},
    onToggleTimer: () -> Unit = {},
    onResetTimer: () -> Unit = {},
    onSetTorchLevel: (Int) -> Unit = {},
    onToggleRecordingPause: () -> Unit = {},
    onStopRecording: () -> Unit = {},
    onExitNavigation: () -> Unit = {},
    onQuickToolClick: (QuickToolType) -> Unit = {},
    onLaunchApp: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val primary = uiState.primaryActivity
    val mode = uiState.mode
    val isAnimating = uiState.shouldAnimate
    val anchor = settings.resolvedAnchor()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp.coerceAtLeast(320)

    val layoutStyle = settings.expansionLayoutStyle
    val isDetachedLayout = layoutStyle != ExpansionLayoutStyle.CLASSIC
    val isDropletMode = layoutStyle == ExpansionLayoutStyle.DROPLET
    val isSplitMode = layoutStyle == ExpansionLayoutStyle.SPLIT

    val gpuSpring: SpringSpec<Float> = remember(settings.animationSpeed, settings.springFlexibility) {
        spring(
            dampingRatio = settings.animationSpeed.dampingRatio(settings.springFlexibility),
            stiffness = settings.animationSpeed.stiffness
        )
    }
    val dpSpring: SpringSpec<Dp> = remember(settings.animationSpeed, settings.springFlexibility) {
        spring(
            dampingRatio = settings.animationSpeed.dampingRatio(settings.springFlexibility),
            stiffness = settings.animationSpeed.stiffness
        )
    }

    var replyBoxOpen by remember(primary?.id) { mutableStateOf(false) }
    var lastExpandedActivity by remember { mutableStateOf<LiveActivity?>(primary) }
    LaunchedEffect(mode, primary?.id, primary) {
        if (mode == IslandMode.EXPANDED && primary != null) {
            lastExpandedActivity = primary
        } else {
            replyBoxOpen = false
            onReplyFocusChanged(false)
            onExpandedHeightMeasuredDp(null)
        }
    }

    // Detached GPU spring progress (0f = compact pill, 1f = expanded card)
    val dropletAnim = remember { Animatable(if (mode == IslandMode.EXPANDED) 1f else 0f) }
    LaunchedEffect(mode, isDetachedLayout, isAnimating) {
        if (!isDetachedLayout) {
            dropletAnim.snapTo(if (mode == IslandMode.EXPANDED) 1f else 0f)
        } else if (mode == IslandMode.EXPANDED) {
            if (isAnimating) {
                dropletAnim.animateTo(targetValue = 1f, animationSpec = gpuSpring)
            } else {
                dropletAnim.snapTo(1f)
            }
        } else {
            if (isAnimating) {
                dropletAnim.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.84f, stiffness = settings.animationSpeed.stiffness)
                )
            } else {
                dropletAnim.snapTo(0f)
            }
        }
    }

    // Subtle tap bounce feedback on idle pill
    var idleBouncing by remember { mutableStateOf(false) }
    LaunchedEffect(uiState.idlePulseNonce) {
        if (uiState.idlePulseNonce > 0L && settings.idleTouchReact) {
            idleBouncing = true
            delay(180L)
            idleBouncing = false
        }
    }
    val idleScale by animateFloatAsState(
        targetValue = if (idleBouncing) 1.09f else 1.0f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 500f),
        label = "idle_bounce"
    )

    val pillMode = if (isDetachedLayout && mode == IslandMode.EXPANDED) {
        if (primary != null) IslandMode.COMPACT else IslandMode.IDLE
    } else {
        mode
    }

    val pillWidthDp = IslandLayoutMath.computeTargetWidthDp(
        mode = pillMode,
        primary = primary,
        settings = settings,
        screenWidthDp = screenWidthDp.toFloat()
    )
    val pillHeightDp = when (pillMode) {
        IslandMode.IDLE -> settings.compactHeightDp.coerceIn(28f, 48f)
        else -> max(settings.compactHeightDp, 34f).coerceAtMost(48f)
    }

    val expandedActivity = if (mode == IslandMode.EXPANDED) primary else lastExpandedActivity
    val hasMultiActivities = uiState.activeActivities.size > 1
    val multiDotsExtraDp = if (hasMultiActivities && expandedActivity !is LiveActivity.FlashlightActivity && expandedActivity !is LiveActivity.FaceIdActivity) 14f else 0f

    val expandedWidthDp = IslandLayoutMath.computeTargetWidthDp(
        mode = IslandMode.EXPANDED,
        primary = expandedActivity,
        settings = settings,
        screenWidthDp = screenWidthDp.toFloat()
    )
    val rawExpandedHeightDp = IslandLayoutMath.computeExpandedHeightDp(
        activity = expandedActivity,
        settings = settings,
        replyBoxOpen = replyBoxOpen,
        hasMultiActivities = hasMultiActivities
    )
    val isExpandedWrapHeight = usesWrapContentHeight(expandedActivity)

    val expandedCornerDp = when (expandedActivity) {
        is LiveActivity.FaceIdActivity -> 36f
        is LiveActivity.FlashlightActivity -> 32f
        else -> 28f
    }

    val effectiveTopDp = IslandLayoutMath.computeEffectiveTopOffsetDp(settings)
    val pillBounds = IslandLayoutMath.computeHorizontalBoundsDp(pillMode, primary, settings, screenWidthDp.toFloat())
    val pillSafeZones = IslandLayoutMath.computeCutoutSafeZones(
        islandLeftDp = pillBounds.leftDp,
        islandRightDp = pillBounds.rightDp,
        islandTopDp = effectiveTopDp,
        islandBottomDp = effectiveTopDp + pillHeightDp,
        settings = settings,
        screenWidthDp = screenWidthDp.toFloat()
    )

    val expandedTopSafePadDp = if (settings.cutoutPlacementMode == CutoutPlacementMode.OVER_CUTOUT && !isDetachedLayout) {
        (settings.cutoutBottomDp - effectiveTopDp + 4f).coerceAtLeast(0f)
    } else 0f
    val expandedHeightDp = rawExpandedHeightDp + expandedTopSafePadDp

    val standardTargetW = if (mode == IslandMode.EXPANDED && !isDetachedLayout) expandedWidthDp.dp else pillWidthDp.dp
    val standardTargetH = if (mode == IslandMode.EXPANDED && !isDetachedLayout) expandedHeightDp.dp else pillHeightDp.dp
    val standardTargetR = if (mode == IslandMode.EXPANDED && !isDetachedLayout) expandedCornerDp.dp else settings.cornerRadiusDp.dp.coerceIn(18.dp, 32.dp)

    val animWidth by animateDpAsState(targetValue = standardTargetW, animationSpec = dpSpring, label = "island_w")
    val animHeight by animateDpAsState(targetValue = standardTargetH, animationSpec = dpSpring, label = "island_h")
    val animCorner by animateDpAsState(targetValue = standardTargetR, animationSpec = dpSpring, label = "island_r")

    val accentColor = Color(primary?.accentColorArgb ?: settings.tintColorArgb)
    val expandedAccentColor = Color(expandedActivity?.accentColorArgb ?: settings.tintColorArgb)
    val isMediaPlaying = (primary as? LiveActivity.MediaActivity)?.isPlaying ?: true
    val hiddenAlpha = if (mode == IslandMode.IDLE && settings.idleDisplayMode == IdleDisplayMode.HIDDEN) 0f else 1f

    // Directional swipe-to-switch state shared cleanly between compact pill and expanded card
    var swipeDirection by remember { mutableIntStateOf(1) }
    var dragOffsetPx by remember { mutableFloatStateOf(0f) }
    val animatedSwipeX by animateFloatAsState(
        targetValue = dragOffsetPx,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
        label = "swipe_follow"
    )

    var isPillPressed by remember { mutableStateOf(false) }
    val pillPressScale by animateFloatAsState(
        targetValue = if (isPillPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 520f),
        label = "pill_press_scale"
    )

    var cumulativeDrag by remember { mutableFloatStateOf(0f) }
    var verticalDrag by remember { mutableFloatStateOf(0f) }

    val detachedActivity = expandedActivity?.takeIf { isDetachedLayout && (mode == IslandMode.EXPANDED || dropletAnim.value > 0.01f) }
    val dropDistanceDp = pillHeightDp + 10f
    val dropDistancePx = with(density) { dropDistanceDp.dp.toPx() }
    val liquidNeckPath = remember { Path() }

    val rootModifier = if (useScreenAbsolutePlacement) {
        modifier.fillMaxSize().background(Color.Transparent)
    } else {
        modifier.background(Color.Transparent)
    }

    val pillPlacementModifier = if (useScreenAbsolutePlacement) {
        if (mode == IslandMode.EXPANDED && !isDetachedLayout) {
            Modifier
                .fillMaxWidth()
                .padding(top = effectiveTopDp.dp)
        } else {
            Modifier.padding(top = effectiveTopDp.dp, start = pillBounds.leftDp.dp)
        }
    } else {
        Modifier
    }

    Box(
        modifier = rootModifier,
        contentAlignment = if (useScreenAbsolutePlacement) {
            if (mode == IslandMode.EXPANDED && !isDetachedLayout) Alignment.TopCenter else Alignment.TopStart
        } else if (detachedActivity != null) {
            Alignment.TopCenter
        } else when (anchor) {
            AnchorMode.LEFT_EDGE -> Alignment.TopStart
            AnchorMode.RIGHT_EDGE -> Alignment.TopEnd
            else -> Alignment.TopCenter
        }
    ) {
        // Upper Pill Layer (stays cleanly locked to DisplayCutout; NO right-side tab switch button!)
        Box(
            modifier = pillPlacementModifier,
            contentAlignment = if (mode == IslandMode.EXPANDED && !isDetachedLayout) Alignment.TopCenter else Alignment.TopStart
        ) {
            // Left & right GPU-translated split ears strictly during SPLIT expansion
            if (isSplitMode && detachedActivity != null) {
                Box(
                    modifier = Modifier
                        .size(width = 14.dp, height = pillHeightDp.dp)
                        .graphicsLayer {
                            val p = dropletAnim.value.coerceIn(0f, 1f)
                            alpha = (p * 0.92f).coerceIn(0f, 0.92f)
                            translationX = -p * 12.dp.toPx()
                        }
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.92f))
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(width = 14.dp, height = pillHeightDp.dp)
                        .graphicsLayer {
                            val p = dropletAnim.value.coerceIn(0f, 1f)
                            alpha = (p * 0.92f).coerceIn(0f, 0.92f)
                            translationX = p * 12.dp.toPx()
                        }
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.92f))
                )
            }

            val classicWrapHeight = !isDetachedLayout && mode == IslandMode.EXPANDED && isExpandedWrapHeight
            val pillSurfaceSizeModifier = if (classicWrapHeight) {
                Modifier.width(animWidth).wrapContentHeight().heightIn(min = 68.dp)
            } else {
                Modifier.size(width = animWidth, height = animHeight)
            }

            IslandSurface(
                settings = settings,
                accentColor = accentColor,
                cornerRadius = animCorner,
                hasActiveContent = primary != null,
                isAnimating = isAnimating,
                isExpandedCard = !isDetachedLayout && mode == IslandMode.EXPANDED,
                isMediaCard = primary is LiveActivity.MediaActivity,
                isMediaPlaying = isMediaPlaying,
                modifier = Modifier
                    .graphicsLayer {
                        alpha = hiddenAlpha
                        scaleX = idleScale * pillPressScale
                        scaleY = idleScale * pillPressScale
                        translationX = animatedSwipeX
                    }
                    .then(pillSurfaceSizeModifier)
                    .onGloballyPositioned { coords ->
                        if (!isDetachedLayout && mode == IslandMode.EXPANDED) {
                            onExpandedHeightMeasuredDp(coords.size.height / density.density)
                        }
                    }
                    .pointerInput(settings.gestures, settings.idleDoubleTapAction, settings.idleLongPressAction, settings.hapticsEnabled, settings.vibrateOnLongPress) {
                        detectTapGestures(
                            onPress = {
                                isPillPressed = true
                                try {
                                    tryAwaitRelease()
                                } finally {
                                    isPillPressed = false
                                }
                            },
                            onTap = {
                                if (settings.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onInteraction()
                                onGesture(GestureType.SINGLE_TAP)
                            },
                            onDoubleTap = {
                                if (settings.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onInteraction()
                                onGesture(GestureType.DOUBLE_TAP)
                            },
                            onLongPress = {
                                if (settings.vibrateOnLongPress && settings.hapticsEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                onInteraction()
                                onGesture(GestureType.LONG_PRESS)
                            }
                        )
                    }
                    .pointerInput(settings.gestures, mode, hasMultiActivities, settings.hapticsEnabled) {
                        detectHorizontalDragGestures(
                            onDragStart = {
                                cumulativeDrag = 0f
                                dragOffsetPx = 0f
                            },
                            onDragCancel = {
                                cumulativeDrag = 0f
                                dragOffsetPx = 0f
                            },
                            onDragEnd = {
                                if (hasMultiActivities && abs(cumulativeDrag) > 36f) {
                                    swipeDirection = if (cumulativeDrag < 0f) 1 else -1
                                    if (settings.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onCycleActivity(swipeDirection)
                                } else if (mode != IslandMode.EXPANDED) {
                                    if (cumulativeDrag < -48f) onGesture(GestureType.SWIPE_LEFT)
                                    else if (cumulativeDrag > 48f) onGesture(GestureType.SWIPE_RIGHT)
                                }
                                cumulativeDrag = 0f
                                dragOffsetPx = 0f
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                cumulativeDrag += dragAmount
                                if (hasMultiActivities) {
                                    dragOffsetPx = (dragOffsetPx + dragAmount * 0.35f).coerceIn(-28f, 28f)
                                }
                            }
                        )
                    }
                    .pointerInput(mode, primary != null, settings.hapticsEnabled, expandedActivity is LiveActivity.FlashlightActivity) {
                        if (mode == IslandMode.EXPANDED && expandedActivity is LiveActivity.FlashlightActivity) {
                            return@pointerInput
                        }
                        detectVerticalDragGestures(
                            onDragStart = { verticalDrag = 0f },
                            onDragEnd = {
                                if (mode != IslandMode.EXPANDED && primary != null && verticalDrag > 28f) {
                                    if (settings.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onInteraction()
                                    onExpand()
                                } else if (mode == IslandMode.EXPANDED && verticalDrag < -28f) {
                                    if (settings.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onCollapse()
                                }
                                verticalDrag = 0f
                            },
                            onVerticalDrag = { _, dragAmount -> verticalDrag += dragAmount }
                        )
                    }
            ) {
                AnimatedContent(
                    targetState = Pair(if (!isDetachedLayout && mode == IslandMode.EXPANDED) IslandMode.EXPANDED else pillMode, primary),
                    transitionSpec = {
                        (slideInHorizontally(animationSpec = tween(200)) { w -> swipeDirection * (w / 3) } + fadeIn(tween(180))) togetherWith
                            (slideOutHorizontally(animationSpec = tween(160)) { w -> -swipeDirection * (w / 3) } + fadeOut(tween(140)))
                    },
                    label = "island_content"
                ) { (currentMode, activity) ->
                    when {
                        currentMode == IslandMode.IDLE || activity == null -> {
                            Box(
                                modifier = Modifier.size(width = animWidth, height = animHeight),
                                contentAlignment = when (anchor) {
                                    AnchorMode.LEFT_EDGE -> Alignment.CenterStart
                                    AnchorMode.RIGHT_EDGE -> Alignment.CenterEnd
                                    else -> Alignment.Center
                                }
                            ) {
                                if (settings.idleDisplayMode == IdleDisplayMode.PILL && pillSafeZones.intersectsCutout) {
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 6.dp)
                                            .size(width = settings.cutoutWidthDp.coerceIn(22f, 80f).dp, height = 20.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black)
                                    )
                                }
                            }
                        }
                        currentMode == IslandMode.EXPANDED -> {
                            val wrapHere = usesWrapContentHeight(activity)
                            Column(
                                modifier = if (wrapHere) Modifier.fillMaxWidth().wrapContentHeight() else Modifier.fillMaxSize()
                            ) {
                                if (expandedTopSafePadDp > 0f) {
                                    Spacer(modifier = Modifier.height(expandedTopSafePadDp.dp))
                                }
                                val innerHolderModifier = if (wrapHere) Modifier.fillMaxWidth().wrapContentHeight() else Modifier.weight(1f).fillMaxWidth()
                                Box(modifier = innerHolderModifier) {
                                    ExpandedContent(
                                        activity = activity,
                                        settings = settings,
                                        uiState = uiState,
                                        bitmapCache = bitmapCache,
                                        isAnimating = isAnimating,
                                        replyBoxOpen = replyBoxOpen,
                                        onOpenReplyBox = {
                                            replyBoxOpen = true
                                            onInteraction()
                                            onReplyFocusChanged(true)
                                        },
                                        onInteraction = onInteraction,
                                        onCollapse = onCollapse,
                                        onDismiss = onDismiss,
                                        onMediaPlayPause = onMediaPlayPause,
                                        onMediaPrev = onMediaPrev,
                                        onMediaNext = onMediaNext,
                                        onMediaSeek = onMediaSeek,
                                        onOpenMediaApp = onOpenMediaApp,
                                        onOpenAudioOutput = onOpenAudioOutput,
                                        onOpenBatteryInfo = onOpenBatteryInfo,
                                        onOpenNotification = onOpenNotification,
                                        onNotificationAction = onNotificationAction,
                                        onQuickReplySend = { key, txt ->
                                            replyBoxOpen = false
                                            onQuickReplySend(key, txt)
                                        },
                                        onReplyFocusChanged = onReplyFocusChanged,
                                        onAnswerCall = onAnswerCall,
                                        onDeclineCall = onDeclineCall,
                                        onToggleStopwatch = onToggleStopwatch,
                                        onResetStopwatch = onResetStopwatch,
                                        onToggleTimer = onToggleTimer,
                                        onResetTimer = onResetTimer,
                                        onSetTorchLevel = onSetTorchLevel,
                                        onToggleRecordingPause = onToggleRecordingPause,
                                        onStopRecording = onStopRecording,
                                        onExitNavigation = onExitNavigation,
                                        onQuickToolClick = onQuickToolClick,
                                        onLaunchApp = onLaunchApp
                                    )
                                }
                                if (hasMultiActivities && multiDotsExtraDp > 0f) {
                                    MultiActivityPageDots(
                                        activities = uiState.activeActivities,
                                        currentId = activity.id,
                                        onSelect = onSelectActivity
                                    )
                                }
                            }
                        }
                        else -> {
                            CutoutAwareCompactRow(
                                activity = activity,
                                settings = settings,
                                safeZones = pillSafeZones,
                                anchor = anchor,
                                bitmapCache = bitmapCache,
                                isAnimating = isAnimating
                            )
                        }
                    }
                }
            }
        }

        // Detached 120Hz Pure GPU Expansion Layer (DROPLET, SATELLITE, SPLIT)
        if (detachedActivity != null) {
            val detachedHostModifier = if (useScreenAbsolutePlacement) {
                Modifier
                    .fillMaxWidth()
                    .padding(top = effectiveTopDp.dp)
            } else {
                Modifier
            }
            val detachedWrap = usesWrapContentHeight(detachedActivity)
            val cardSizeModifier = if (detachedWrap) {
                Modifier.width(expandedWidthDp.dp).wrapContentHeight().heightIn(min = 68.dp)
            } else {
                Modifier.size(width = expandedWidthDp.dp, height = rawExpandedHeightDp.dp)
            }

            Box(
                modifier = detachedHostModifier,
                contentAlignment = Alignment.TopCenter
            ) {
                // Liquid droplet neck drawn with drawWithCache + GPU alpha lambda
                if (isDropletMode) {
                    Box(
                        modifier = Modifier
                            .padding(top = (pillHeightDp - 4f).coerceAtLeast(0f).dp)
                            .size(width = 48.dp, height = 24.dp)
                            .graphicsLayer {
                                val p = dropletAnim.value.coerceIn(0f, 1f)
                                val frame = DropletPhysics.computeFrame(
                                    progress = p,
                                    isExpanding = mode == IslandMode.EXPANDED,
                                    targetExpandedWidthDp = expandedWidthDp,
                                    targetExpandedHeightDp = rawExpandedHeightDp,
                                    targetExpandedCornerDp = expandedCornerDp,
                                    dropDistanceDp = dropDistanceDp
                                )
                                alpha = frame.neckAlpha
                            }
                            .drawWithCache {
                                val w = size.width
                                val h = size.height
                                liquidNeckPath.reset()
                                liquidNeckPath.moveTo(w * 0.14f, 0f)
                                liquidNeckPath.quadraticTo(w * 0.5f, h * 0.72f, w * 0.30f, h)
                                liquidNeckPath.lineTo(w * 0.70f, h)
                                liquidNeckPath.quadraticTo(w * 0.5f, h * 0.72f, w * 0.86f, 0f)
                                liquidNeckPath.close()
                                onDrawBehind {
                                    drawPath(liquidNeckPath, color = Color.Black)
                                }
                            }
                    )
                }

                // Fixed target-size card container driven strictly by GPU graphicsLayer transform (zero per-frame relayout!)
                Box(
                    modifier = Modifier
                        .padding(top = dropDistanceDp.dp)
                        .graphicsLayer {
                            val p = dropletAnim.value.coerceIn(0f, 1f)
                            transformOrigin = TransformOrigin(0.5f, 0f)
                            when (layoutStyle) {
                                ExpansionLayoutStyle.SATELLITE -> {
                                    val dir = if (anchor == AnchorMode.RIGHT_EDGE) -1f else 1f
                                    translationX = dir * (1f - p) * 44.dp.toPx() + animatedSwipeX
                                    translationY = -dropDistancePx * 0.45f * (1f - p)
                                    scaleX = 0.62f + 0.38f * p
                                    scaleY = 0.56f + 0.44f * p
                                    alpha = p.coerceIn(0f, 1f)
                                }
                                ExpansionLayoutStyle.SPLIT -> {
                                    translationX = animatedSwipeX
                                    translationY = -dropDistancePx * 0.35f * (1f - p)
                                    scaleX = 0.72f + 0.28f * p
                                    scaleY = 0.48f + 0.52f * p
                                    alpha = p.coerceIn(0f, 1f)
                                }
                                else -> {
                                    translationX = animatedSwipeX
                                    translationY = -dropDistancePx * 0.72f * (1f - p)
                                    scaleX = 0.20f + 0.80f * p
                                    scaleY = 0.24f + 0.76f * p
                                    alpha = (p / 0.14f).coerceIn(0f, 1f)
                                }
                            }
                        }
                        .onGloballyPositioned { coords ->
                            if (mode == IslandMode.EXPANDED) {
                                onExpandedHeightMeasuredDp(coords.size.height / density.density)
                            }
                        }
                ) {
                    IslandSurface(
                        settings = settings,
                        accentColor = expandedAccentColor,
                        cornerRadius = expandedCornerDp.dp,
                        hasActiveContent = true,
                        isAnimating = isAnimating,
                        isExpandedCard = true,
                        isMediaCard = detachedActivity is LiveActivity.MediaActivity,
                        isMediaPlaying = (detachedActivity as? LiveActivity.MediaActivity)?.isPlaying ?: true,
                        modifier = cardSizeModifier
                            .pointerInput(hasMultiActivities, settings.hapticsEnabled) {
                                detectHorizontalDragGestures(
                                    onDragStart = {
                                        cumulativeDrag = 0f
                                        dragOffsetPx = 0f
                                    },
                                    onDragCancel = {
                                        cumulativeDrag = 0f
                                        dragOffsetPx = 0f
                                    },
                                    onDragEnd = {
                                        if (hasMultiActivities && abs(cumulativeDrag) > 36f) {
                                            swipeDirection = if (cumulativeDrag < 0f) 1 else -1
                                            if (settings.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onCycleActivity(swipeDirection)
                                        }
                                        cumulativeDrag = 0f
                                        dragOffsetPx = 0f
                                    },
                                    onHorizontalDrag = { _, dragAmount ->
                                        cumulativeDrag += dragAmount
                                        if (hasMultiActivities) {
                                            dragOffsetPx = (dragOffsetPx + dragAmount * 0.35f).coerceIn(-28f, 28f)
                                        }
                                    }
                                )
                            }
                            .pointerInput(settings.hapticsEnabled, detachedActivity is LiveActivity.FlashlightActivity) {
                                if (detachedActivity is LiveActivity.FlashlightActivity) return@pointerInput
                                detectVerticalDragGestures(
                                    onDragStart = { verticalDrag = 0f },
                                    onDragEnd = {
                                        if (verticalDrag < -28f) {
                                            if (settings.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onCollapse()
                                        }
                                        verticalDrag = 0f
                                    },
                                    onVerticalDrag = { _, dragAmount -> verticalDrag += dragAmount }
                                )
                            }
                    ) {
                        Column(
                            modifier = (if (detachedWrap) Modifier.fillMaxWidth().wrapContentHeight() else Modifier.fillMaxSize())
                                .graphicsLayer {
                                    val p = dropletAnim.value.coerceIn(0f, 1f)
                                    alpha = ((p - 0.32f) / 0.68f).coerceIn(0f, 1f)
                                }
                        ) {
                            val contentHolderModifier = if (detachedWrap) Modifier.fillMaxWidth().wrapContentHeight() else Modifier.weight(1f).fillMaxWidth()
                            Box(modifier = contentHolderModifier) {
                                AnimatedContent(
                                    targetState = detachedActivity,
                                    transitionSpec = {
                                        (slideInHorizontally(animationSpec = tween(200)) { w -> swipeDirection * (w / 3) } + fadeIn(tween(180))) togetherWith
                                            (slideOutHorizontally(animationSpec = tween(160)) { w -> -swipeDirection * (w / 3) } + fadeOut(tween(140)))
                                    },
                                    label = "detached_card_switch"
                                ) { activeCard ->
                                    ExpandedContent(
                                        activity = activeCard,
                                        settings = settings,
                                        uiState = uiState,
                                        bitmapCache = bitmapCache,
                                        isAnimating = isAnimating,
                                        replyBoxOpen = replyBoxOpen,
                                        onOpenReplyBox = {
                                            replyBoxOpen = true
                                            onInteraction()
                                            onReplyFocusChanged(true)
                                        },
                                        onInteraction = onInteraction,
                                        onCollapse = onCollapse,
                                        onDismiss = onDismiss,
                                        onMediaPlayPause = onMediaPlayPause,
                                        onMediaPrev = onMediaPrev,
                                        onMediaNext = onMediaNext,
                                        onMediaSeek = onMediaSeek,
                                        onOpenMediaApp = onOpenMediaApp,
                                        onOpenAudioOutput = onOpenAudioOutput,
                                        onOpenBatteryInfo = onOpenBatteryInfo,
                                        onOpenNotification = onOpenNotification,
                                        onNotificationAction = onNotificationAction,
                                        onQuickReplySend = { key, txt ->
                                            replyBoxOpen = false
                                            onQuickReplySend(key, txt)
                                        },
                                        onReplyFocusChanged = onReplyFocusChanged,
                                        onAnswerCall = onAnswerCall,
                                        onDeclineCall = onDeclineCall,
                                        onToggleStopwatch = onToggleStopwatch,
                                        onResetStopwatch = onResetStopwatch,
                                        onToggleTimer = onToggleTimer,
                                        onResetTimer = onResetTimer,
                                        onSetTorchLevel = onSetTorchLevel,
                                        onToggleRecordingPause = onToggleRecordingPause,
                                        onStopRecording = onStopRecording,
                                        onExitNavigation = onExitNavigation,
                                        onQuickToolClick = onQuickToolClick,
                                        onLaunchApp = onLaunchApp
                                    )
                                }
                            }
                            if (hasMultiActivities && multiDotsExtraDp > 0f) {
                                MultiActivityPageDots(
                                    activities = uiState.activeActivities,
                                    currentId = detachedActivity.id,
                                    onSelect = onSelectActivity
                                )
                            }
                        }
                    }

                    // Bright luminous rim strictly during detaching droplet phase using drawWithCache
                    if (isDropletMode) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .graphicsLayer {
                                    val p = dropletAnim.value.coerceIn(0f, 1f)
                                    alpha = DropletPhysics.computeFrame(
                                        progress = p,
                                        isExpanding = mode == IslandMode.EXPANDED,
                                        targetExpandedWidthDp = expandedWidthDp,
                                        targetExpandedHeightDp = rawExpandedHeightDp,
                                        targetExpandedCornerDp = expandedCornerDp,
                                        dropDistanceDp = dropDistanceDp
                                    ).orbRimAlpha
                                }
                                .drawWithCache {
                                    val strokePx = 1.9.dp.toPx()
                                    val inset = strokePx / 2f
                                    val cr = CornerRadius((expandedCornerDp.dp.toPx() - inset).coerceAtLeast(0f))
                                    val brush = Brush.linearGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.92f),
                                            expandedAccentColor.copy(alpha = 0.85f),
                                            Color.White.copy(alpha = 0.45f)
                                        )
                                    )
                                    val drawSize = Size((size.width - strokePx).coerceAtLeast(1f), (size.height - strokePx).coerceAtLeast(1f))
                                    val stroke = Stroke(width = strokePx)
                                    onDrawBehind {
                                        drawRoundRect(
                                            brush = brush,
                                            topLeft = Offset(inset, inset),
                                            size = drawSize,
                                            cornerRadius = cr,
                                            style = stroke
                                        )
                                    }
                                }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MultiActivityPageDots(
    activities: List<LiveActivity>,
    currentId: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        activities.forEach { act ->
            val selected = act.id == currentId
            Box(
                modifier = Modifier
                    .size(width = if (selected) 16.dp else 6.dp, height = 5.dp)
                    .clip(CircleShape)
                    .background(if (selected) Color.White.copy(alpha = 0.92f) else Color.White.copy(alpha = 0.30f))
                    .iosSpringClickable(pressScale = 0.90f) { onSelect(act.id) }
            )
        }
    }
}

@Composable
private fun CutoutAwareCompactRow(
    activity: LiveActivity,
    settings: AuraSettings,
    safeZones: CutoutSafeZones,
    anchor: AnchorMode,
    bitmapCache: BitmapLruCache?,
    isAnimating: Boolean
) {
    val accent = Color(activity.accentColorArgb)

    if (safeZones.intersectsCutout && safeZones.deadZoneGapDp > 4f) {
        // Camera dead-zone avoidance: lock left/right zones symmetrically with weight(1f)
        // so text and numbers can never slip behind the DisplayCutout.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when {
                safeZones.leftSafeWidthDp >= 22f && safeZones.rightSafeWidthDp >= 22f -> {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        CompactLeadingIcon(activity, settings, bitmapCache, accent, isAnimating)
                    }
                    // Camera dead zone spacer (zero text!)
                    Box(
                        modifier = Modifier
                            .width(safeZones.deadZoneGapDp.dp)
                            .height(22.dp)
                            .background(Color.Black, CircleShape)
                    )
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        CompactTrailingValue(activity, accent, isAnimating)
                    }
                }
                safeZones.leftSafeWidthDp < 22f || anchor == AnchorMode.LEFT_EDGE -> {
                    Box(
                        modifier = Modifier
                            .width(safeZones.deadZoneGapDp.coerceAtLeast(24f).dp)
                            .height(22.dp)
                            .background(Color.Black, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        CompactContent(activity, settings, bitmapCache, isAnimating)
                    }
                }
                else -> {
                    Box(modifier = Modifier.weight(1f)) {
                        CompactContent(activity, settings, bitmapCache, isAnimating)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .width(safeZones.deadZoneGapDp.coerceAtLeast(24f).dp)
                            .height(22.dp)
                            .background(Color.Black, CircleShape)
                    )
                }
            }
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            CompactContent(activity, settings, bitmapCache, isAnimating)
        }
    }
}

@Composable
private fun CompactLeadingIcon(
    activity: LiveActivity,
    settings: AuraSettings,
    bitmapCache: BitmapLruCache?,
    accent: Color,
    isAnimating: Boolean
) {
    when (activity) {
        is LiveActivity.MediaActivity -> AvatarOrBadge(bitmapCache?.get(activity.albumArtKey), Icons.Rounded.MusicNote, accent, 20.dp, 5.dp)
        is LiveActivity.ChargingActivity -> Icon(Icons.Rounded.Bolt, null, tint = accent, modifier = Modifier.size(18.dp))
        is LiveActivity.NotificationActivity -> {
            val bmp = if (settings.showAvatars) bitmapCache?.get(activity.avatarKey) ?: bitmapCache?.get(activity.appIconKey)
            else bitmapCache?.get(activity.appIconKey)
            AvatarOrBadge(bmp, Icons.Rounded.Notifications, accent, 20.dp, 10.dp)
        }
        is LiveActivity.CallActivity -> Icon(Icons.Rounded.Call, null, tint = accent, modifier = Modifier.size(16.dp))
        is LiveActivity.BluetoothActivity -> BluetoothConnectBadge(activity.category, activity.batteryLevel, accent, isAnimating, size = 20.dp)
        is LiveActivity.TimerActivity, is LiveActivity.StopwatchActivity -> Icon(Icons.Rounded.Timer, null, tint = accent, modifier = Modifier.size(16.dp))
        is LiveActivity.FaceIdActivity -> Icon(
            if (activity.status == FaceIdStatus.UNLOCKED) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
            contentDescription = null,
            tint = Color(0xFF30D158),
            modifier = Modifier.size(16.dp)
        )
        is LiveActivity.FlashlightActivity -> Icon(Icons.Rounded.FlashlightOn, null, tint = accent, modifier = Modifier.size(16.dp))
        is LiveActivity.RecordingActivity -> Box(modifier = Modifier.size(9.dp).background(Color(0xFFFF3B30), CircleShape))
        else -> Icon(Icons.Rounded.Notifications, null, tint = accent, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun CompactTrailingValue(
    activity: LiveActivity,
    accent: Color,
    isAnimating: Boolean
) {
    when (activity) {
        is LiveActivity.ChargingActivity -> Text(
            "%${activity.level}",
            color = Color.White,
            style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        is LiveActivity.MediaActivity -> AudioVisualizer(activity.isPlaying && isAnimating, accent, 3, Modifier.size(16.dp, 13.dp))
        is LiveActivity.BluetoothActivity -> activity.batteryLevel?.let {
            Text(
                "%$it",
                color = Color(0xFF34C759),
                style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
        is LiveActivity.TimerActivity -> LiveCountdownText(activity.endAtElapsedMs, activity.remainingMsWhenPaused, activity.isRunning && isAnimating, accent, 10)
        is LiveActivity.StopwatchActivity -> LiveElapsedText(activity.startedAtElapsedMs, activity.accumulatedMs, activity.isRunning && isAnimating, accent, 10)
        is LiveActivity.RecordingActivity -> LiveElapsedText(activity.startedAtElapsedMs, activity.accumulatedMs, activity.isRecording && !activity.isPaused && isAnimating, Color(0xFFFF453A), 10)
        is LiveActivity.FlashlightActivity -> Text(
            if (activity.isOn) "%${activity.brightnessPercent}" else "0%",
            color = accent,
            style = TabularNumericStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
        is LiveActivity.FaceIdActivity -> FaceIdCompactScanRing(
            unlocked = activity.status == FaceIdStatus.UNLOCKED,
            isAnimating = isAnimating,
            modifier = Modifier.size(18.dp)
        )
        else -> Box(modifier = Modifier.size(7.dp).background(accent, CircleShape))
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
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        when (activity) {
            is LiveActivity.MediaActivity -> {
                AvatarOrBadge(bitmapCache?.get(activity.albumArtKey), Icons.Rounded.MusicNote, accent, 24.dp, 6.dp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    activity.title,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                AudioVisualizer(
                    isPlaying = activity.isPlaying && isAnimating,
                    accentColor = accent,
                    barCount = 5,
                    modifier = Modifier.width(22.dp).height(15.dp)
                )
            }
            is LiveActivity.ChargingActivity -> {
                Icon(Icons.Rounded.BatteryChargingFull, null, tint = accent, modifier = Modifier.size(18.dp))
                Text(
                    "${activity.level}%",
                    color = Color.White,
                    style = TabularNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                ChargingIndicatorCanvas(
                    level = activity.level,
                    style = settings.chargingAnimationStyle,
                    accentColor = accent,
                    isCharging = activity.isCharging,
                    isAnimating = isAnimating,
                    modifier = Modifier.width(32.dp).height(15.dp)
                )
            }
            is LiveActivity.NotificationActivity -> {
                val bmp = if (settings.showAvatars) bitmapCache?.get(activity.avatarKey) ?: bitmapCache?.get(activity.appIconKey)
                else bitmapCache?.get(activity.appIconKey)
                AvatarOrBadge(bmp, Icons.Rounded.Notifications, accent, 22.dp, 11.dp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    activity.senderName ?: activity.groupName ?: activity.appName,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(modifier = Modifier.size(7.dp).background(accent, CircleShape))
            }
            is LiveActivity.CallActivity -> {
                Icon(Icons.Rounded.Call, null, tint = accent, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    activity.callerName,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                LiveElapsedText(activity.startedAtElapsedMs, 0L, !activity.isIncoming && isAnimating, accent, 11)
            }
            is LiveActivity.StopwatchActivity -> {
                Icon(Icons.Rounded.Timer, null, tint = accent, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Sayaç",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                LiveElapsedText(activity.startedAtElapsedMs, activity.accumulatedMs, activity.isRunning && isAnimating, accent, 11)
            }
            is LiveActivity.TimerActivity -> {
                Icon(Icons.Rounded.Timer, null, tint = accent, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    activity.label,
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                LiveCountdownText(activity.endAtElapsedMs, activity.remainingMsWhenPaused, activity.isRunning && isAnimating, accent, 11)
            }
            is LiveActivity.BluetoothActivity -> {
                BluetoothConnectBadge(activity.category, activity.batteryLevel, accent, isAnimating, size = 24.dp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    activity.deviceName,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                activity.batteryLevel?.let {
                    Text(
                        "$it%",
                        color = Color(0xFF30D158),
                        style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
            is LiveActivity.RingerModeActivity -> {
                val (icon, label) = when (activity.mode) {
                    RingerState.SILENT -> Icons.Rounded.NotificationsOff to "Sessiz"
                    RingerState.VIBRATE -> Icons.Rounded.Vibration to "Titreşim"
                    RingerState.NORMAL -> Icons.AutoMirrored.Rounded.VolumeUp to "Zil Açık"
                }
                Icon(icon, null, tint = accent, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    label,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
            is LiveActivity.FlashlightActivity -> {
                Icon(Icons.Rounded.FlashlightOn, null, tint = accent, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    if (activity.isOn) "Fener · %${activity.brightnessPercent}" else "Fener Kapalı",
                    color = Color.White,
                    style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
            is LiveActivity.RecordingActivity -> {
                Box(modifier = Modifier.size(8.dp).background(Color(0xFFFF3B30), CircleShape))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    activity.label,
                    color = Color.White,
                    fontSize = 11.sp,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                LiveElapsedText(activity.startedAtElapsedMs, activity.accumulatedMs, activity.isRecording && !activity.isPaused && isAnimating, Color(0xFFFF453A), 11)
            }
            is LiveActivity.LiveScoreActivity -> {
                Icon(Icons.Rounded.SportsSoccer, null, tint = accent, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    "${activity.homeTeam} ${activity.homeScore}-${activity.awayScore} ${activity.awayTeam}",
                    color = Color.White,
                    style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    activity.minuteText,
                    color = accent,
                    style = TabularNumericStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    softWrap = false
                )
            }
            is LiveActivity.NavigationActivity -> {
                Icon(navIcon(activity.direction), null, tint = accent, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    activity.distanceText,
                    color = Color.White,
                    style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    activity.etaText,
                    color = accent,
                    style = TabularNumericStyle.copy(fontSize = 10.sp),
                    maxLines = 1,
                    softWrap = false
                )
            }
            is LiveActivity.FaceIdActivity -> {
                Icon(
                    if (activity.status == FaceIdStatus.UNLOCKED) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = Color(0xFF30D158),
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                FaceIdCompactScanRing(
                    unlocked = activity.status == FaceIdStatus.UNLOCKED,
                    isAnimating = isAnimating,
                    modifier = Modifier.size(19.dp)
                )
            }
            is LiveActivity.QuickDockActivity -> {
                Icon(Icons.Rounded.Apps, null, tint = accent, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Hızlı Dock",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ExpandedContent(
    activity: LiveActivity,
    settings: AuraSettings,
    uiState: IslandUiState,
    bitmapCache: BitmapLruCache?,
    isAnimating: Boolean,
    replyBoxOpen: Boolean,
    onOpenReplyBox: () -> Unit,
    onInteraction: () -> Unit,
    onCollapse: () -> Unit,
    onDismiss: (String) -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaSeek: (Long) -> Unit,
    onOpenMediaApp: () -> Unit,
    onOpenAudioOutput: () -> Unit,
    onOpenBatteryInfo: () -> Unit,
    onOpenNotification: (String) -> Unit,
    onNotificationAction: (String, Int) -> Unit,
    onQuickReplySend: (String, String) -> Unit,
    onReplyFocusChanged: (Boolean) -> Unit,
    onAnswerCall: (String) -> Unit,
    onDeclineCall: (String) -> Unit,
    onToggleStopwatch: () -> Unit,
    onResetStopwatch: () -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onSetTorchLevel: (Int) -> Unit,
    onToggleRecordingPause: () -> Unit,
    onStopRecording: () -> Unit,
    onExitNavigation: () -> Unit,
    onQuickToolClick: (QuickToolType) -> Unit,
    onLaunchApp: (String) -> Unit
) {
    val accent = Color(activity.accentColorArgb)
    val glassPillButtons = settings.cardTheme == CardThemeStyle.CUSTOM_STUDIO && settings.customDesign.glassRimGlowEnabled
    val baseDensity = LocalDensity.current
    val scaledDensity = remember(baseDensity.density, baseDensity.fontScale, settings.cardFontScale) {
        Density(
            density = baseDensity.density,
            fontScale = baseDensity.fontScale * settings.cardFontScale.factor
        )
    }

    CompositionLocalProvider(LocalDensity provides scaledDensity) {
        when (activity) {
            is LiveActivity.MediaActivity -> ExpandedMediaView(
                activity = activity,
                bitmapCache = bitmapCache,
                accent = accent,
                squigglyEnabled = settings.squigglySeekbar,
                glassButtons = glassPillButtons,
                isAnimating = isAnimating,
                onOpenApp = onOpenMediaApp,
                onOpenAudioOutput = onOpenAudioOutput,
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
                replyBoxOpen = replyBoxOpen,
                onOpenReplyBox = onOpenReplyBox,
                onInteraction = onInteraction,
                onOpen = { onOpenNotification(activity.key) },
                onAction = { idx -> onNotificationAction(activity.key, idx) },
                onQuickReplySend = { txt -> onQuickReplySend(activity.key, txt) },
                onReplyFocusChanged = onReplyFocusChanged,
                onDismiss = { onDismiss(activity.id) }
            )
            is LiveActivity.ChargingActivity -> ExpandedChargingView(
                activity = activity,
                showDetails = settings.showChargingDetails,
                accent = accent,
                isAnimating = isAnimating,
                onOpenBatteryInfo = onOpenBatteryInfo
            )
            is LiveActivity.CallActivity -> ExpandedCallView(activity, bitmapCache, accent, isAnimating, { onAnswerCall(activity.key) }, { onDeclineCall(activity.key) })
            is LiveActivity.StopwatchActivity -> ExpandedStopwatchView(activity, accent, isAnimating, onToggleStopwatch, onResetStopwatch)
            is LiveActivity.TimerActivity -> ExpandedTimerView(activity, accent, isAnimating, onToggleTimer, onResetTimer)
            is LiveActivity.QuickDockActivity -> ExpandedQuickDockView(settings, uiState, onCollapse, onQuickToolClick, onLaunchApp)
            is LiveActivity.BluetoothActivity -> ExpandedBluetoothView(activity, accent, isAnimating)
            is LiveActivity.RingerModeActivity -> Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                val (icon, title) = when (activity.mode) {
                    RingerState.SILENT -> Icons.Rounded.NotificationsOff to "Sessiz Mod"
                    RingerState.VIBRATE -> Icons.Rounded.Vibration to "Titreşim Modu"
                    RingerState.NORMAL -> Icons.AutoMirrored.Rounded.VolumeUp to "Zil Sesi Açık"
                }
                Icon(icon, null, tint = accent, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
            is LiveActivity.FlashlightActivity -> ExpandedFlashlightVolumetricCard(
                activity = activity,
                hapticsEnabled = settings.hapticsEnabled,
                onSetTorchLevel = onSetTorchLevel,
                onInteraction = onInteraction,
                onDismiss = { onDismiss(activity.id) }
            )
            is LiveActivity.RecordingActivity -> ExpandedRecordingView(
                activity = activity,
                isAnimating = isAnimating,
                onTogglePause = onToggleRecordingPause,
                onStop = onStopRecording
            )
            is LiveActivity.LiveScoreActivity -> Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(activity.homeTeam, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(activity.league, color = Color.White.copy(alpha = 0.5f), fontSize = 9.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${activity.homeScore} : ${activity.awayScore}",
                        color = Color.White,
                        style = TabularNumericStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false
                    )
                    Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(accent.copy(alpha = 0.2f)).padding(horizontal = 7.dp, vertical = 2.dp)) {
                        Text(
                            activity.minuteText,
                            color = accent,
                            style = TabularNumericStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(activity.awayTeam, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("CANLI", color = Color(0xFFFF453A), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
            is LiveActivity.NavigationActivity -> ExpandedNavigationView(
                activity = activity,
                accent = accent,
                onExitNavigation = onExitNavigation
            )
            is LiveActivity.FaceIdActivity -> ExpandedFaceIdView(activity, isAnimating)
        }
    }
}

@Composable
private fun ExpandedRecordingView(
    activity: LiveActivity.RecordingActivity,
    isAnimating: Boolean,
    onTogglePause: () -> Unit,
    onStop: () -> Unit
) {
    val red = Color(0xFFFF3B30)
    val running = activity.isRecording && !activity.isPaused
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (running) red else Color(0xFFFF9F0A))
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = activity.label,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            LiveElapsedText(
                startedAtElapsedMs = activity.startedAtElapsedMs,
                baseMs = activity.accumulatedMs,
                isRunning = running && isAnimating,
                color = if (running) Color(0xFFFF453A) else Color(0xFFFF9F0A),
                fontSizeSp = 14
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AudioVisualizer(
                isPlaying = running && isAnimating,
                accentColor = red,
                barCount = 12,
                modifier = Modifier.weight(1f).height(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(0.75.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                    .iosSpringClickable(pressScale = 0.92f) { onTogglePause() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (running) "Duraklat" else "Devam et",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(red)
                    .iosSpringClickable(pressScale = 0.92f) { onStop() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Stop,
                    contentDescription = "Durdur",
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun ExpandedNavigationView(
    activity: LiveActivity.NavigationActivity,
    accent: Color,
    onExitNavigation: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(accent, Color(0xFF0055D4)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = navIcon(activity.direction),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activity.distanceText,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = activity.roadName,
                    color = Color.White.copy(alpha = 0.90f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Text(
            text = "${activity.etaText} • ${activity.remainingDistanceText} • Varış ${activity.arrivalTimeText}",
            color = Color.White.copy(alpha = 0.72f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFFF453A).copy(alpha = 0.22f))
                .border(0.8.dp, Color(0xFFFF453A).copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                .iosSpringClickable(pressScale = 0.96f) { onExitNavigation() }
                .padding(vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Navigasyondan çık",
                color = Color(0xFFFF6961),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ExpandedMediaView(
    activity: LiveActivity.MediaActivity,
    bitmapCache: BitmapLruCache?,
    accent: Color,
    squigglyEnabled: Boolean,
    glassButtons: Boolean,
    isAnimating: Boolean,
    onOpenApp: () -> Unit,
    onOpenAudioOutput: () -> Unit,
    onPlayPause: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit
) {
    val playPillBg = if (glassButtons) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.18f)
    val playPillShape = RoundedCornerShape(17.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .iosSpringClickable(pressScale = 0.98f) { onOpenApp() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarOrBadge(bitmapCache?.get(activity.albumArtKey), Icons.Rounded.MusicNote, accent, 42.dp, 11.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(activity.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(activity.artist, color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(modifier = Modifier.width(8.dp))
            AudioVisualizer(activity.isPlaying && isAnimating, accent, 5, Modifier.width(24.dp).height(18.dp))
        }

        IsolatedMediaProgressSection(
            activity = activity,
            accent = accent,
            squigglyEnabled = squigglyEnabled,
            isAnimating = isAnimating,
            onSeek = onSeek
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.size(34.dp))
            IosOverlayIconButton(onClick = onPrev, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.SkipPrevious, "Önceki", tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Box(
                modifier = Modifier
                    .size(width = 52.dp, height = 34.dp)
                    .clip(playPillShape)
                    .background(playPillBg)
                    .border(0.9.dp, Color.White.copy(alpha = 0.34f), playPillShape)
                    .iosSpringClickable(pressScale = 0.94f) { onPlayPause() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (activity.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = "Oynat/Duraklat",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            IosOverlayIconButton(onClick = onNext, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.SkipNext, "Sonraki", tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(0.75.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                    .iosSpringClickable(pressScale = 0.92f) { onOpenAudioOutput() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.BluetoothAudio,
                    contentDescription = "Ses çıkışı",
                    tint = Color.White.copy(alpha = 0.92f),
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

@Composable
private fun IsolatedMediaProgressSection(
    activity: LiveActivity.MediaActivity,
    accent: Color,
    squigglyEnabled: Boolean,
    isAnimating: Boolean,
    onSeek: (Long) -> Unit
) {
    var currentPos by remember(activity.positionMs, activity.positionUpdatedAtElapsedMs, activity.isPlaying) {
        mutableLongStateOf(activity.positionMs)
    }

    LaunchedEffect(activity.isPlaying, isAnimating, activity.positionMs, activity.positionUpdatedAtElapsedMs) {
        while (activity.isPlaying && isAnimating && activity.durationMs > 0L) {
            val delta = (SystemClock.elapsedRealtime() - activity.positionUpdatedAtElapsedMs).coerceAtLeast(0L)
            currentPos = (activity.positionMs + delta).coerceIn(0L, activity.durationMs)
            delay(1000L)
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        val duration = activity.durationMs.coerceAtLeast(1L)
        SquigglySeekbar(
            progress = (currentPos.toFloat() / duration.toFloat()).coerceIn(0f, 1f),
            isPlaying = activity.isPlaying && isAnimating,
            squigglyEnabled = squigglyEnabled,
            accentColor = accent,
            onSeek = { frac -> currentPos = (frac * duration).toLong() },
            onSeekFinished = { onSeek(currentPos) }
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                formatDuration(currentPos),
                color = Color.White.copy(alpha = 0.70f),
                style = TabularNumericStyle.copy(fontSize = 10.sp),
                maxLines = 1,
                softWrap = false
            )
            val remainingMs = (activity.durationMs - currentPos).coerceAtLeast(0L)
            Text(
                "-${formatDuration(remainingMs)}",
                color = Color.White.copy(alpha = 0.70f),
                style = TabularNumericStyle.copy(fontSize = 10.sp),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun ExpandedBluetoothView(
    activity: LiveActivity.BluetoothActivity,
    accent: Color,
    isAnimating: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            HeadphoneCaseGraphic(activity.category, accent, isAnimating, size = 46.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    activity.deviceName,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val statusColor = if (activity.isConnected) Color(0xFF30D158) else Color(0xFF8E8E93)
                    Box(modifier = Modifier.size(6.dp).background(statusColor, CircleShape))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        if (activity.isConnected) "Bağlandı" else "Bağlantı kesildi",
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        activity.brand.displayName,
                        color = Color.White.copy(alpha = 0.56f),
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        BluetoothBatteryRingsSection(
            overallBattery = activity.batteryLevel,
            leftBattery = activity.leftBattery,
            rightBattery = activity.rightBattery,
            caseBattery = activity.caseBattery
        )
    }
}

@Composable
private fun ExpandedNotificationView(
    activity: LiveActivity.NotificationActivity,
    settings: AuraSettings,
    bitmapCache: BitmapLruCache?,
    accent: Color,
    replyBoxOpen: Boolean,
    onOpenReplyBox: () -> Unit,
    onInteraction: () -> Unit,
    onOpen: () -> Unit,
    onAction: (Int) -> Unit,
    onQuickReplySend: (String) -> Unit,
    onReplyFocusChanged: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val avatarBmp = if (settings.showAvatars) bitmapCache?.get(activity.avatarKey) ?: bitmapCache?.get(activity.appIconKey)
    else bitmapCache?.get(activity.appIconKey)
    var replyText by remember { mutableStateOf("") }
    val showBottomRow = replyBoxOpen || activity.hasQuickReply || activity.actionLabels.isNotEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .iosSpringClickable(pressScale = 0.985f) { onOpen() }
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Box {
                AvatarOrBadge(avatarBmp, Icons.Rounded.Notifications, accent, 38.dp, 19.dp)
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .align(Alignment.BottomEnd)
                        .background(accent, CircleShape)
                        .border(1.5.dp, Color.Black, CircleShape)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            buildString {
                                append(activity.senderName ?: activity.appName)
                                if (activity.isGroup && !activity.groupName.isNullOrBlank()) {
                                    append(" · ")
                                    append(activity.groupName)
                                }
                            },
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.2).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            activity.appName,
                            color = accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        formatRelativeTime(activity.timestampMs),
                        color = Color.White.copy(alpha = 0.55f),
                        style = TabularNumericStyle.copy(fontSize = 11.sp),
                        maxLines = 1,
                        softWrap = false
                    )
                    if (!showBottomRow) {
                        Spacer(modifier = Modifier.width(4.dp))
                        IosOverlayIconButton(onClick = onDismiss, modifier = Modifier.size(22.dp)) {
                            Icon(Icons.Rounded.Close, "Kapat", tint = Color.White.copy(alpha = 0.65f), modifier = Modifier.size(15.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    activity.messageText,
                    color = Color.White.copy(alpha = 0.90f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 19.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (replyBoxOpen) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(0.75.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (replyText.isEmpty()) {
                        Text("Hızlı yanıt yaz...", color = Color.White.copy(alpha = 0.55f), fontSize = 13.sp)
                    }
                    BasicTextField(
                        value = replyText,
                        onValueChange = { replyText = it; onInteraction() },
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                        cursorBrush = SolidColor(accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { onReplyFocusChanged(it.isFocused) }
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .background(accent, CircleShape)
                        .iosSpringClickable(pressScale = 0.90f) {
                            if (replyText.isNotBlank()) {
                                onQuickReplySend(replyText)
                                replyText = ""
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, "Gönder", tint = Color.Black, modifier = Modifier.size(14.dp))
                }
            }
        } else if (showBottomRow) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                activity.actionLabels.filterNot {
                    it.equals("cevapla", ignoreCase = true) ||
                        it.equals("yanıtla", ignoreCase = true) ||
                        it.equals("reply", ignoreCase = true)
                }.take(2).forEach { label ->
                    val origIdx = activity.actionLabels.indexOf(label)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(13.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .iosSpringClickable(pressScale = 0.94f) { onAction(origIdx) }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(label, color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                    }
                }

                if (activity.hasQuickReply || activity.actionLabels.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(15.dp))
                            .background(accent.copy(alpha = 0.28f))
                            .border(0.8.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(15.dp))
                            .iosSpringClickable(pressScale = 0.94f) {
                                if (settings.enableInlineQuickReply && activity.hasQuickReply) {
                                    onOpenReplyBox()
                                } else if (activity.actionLabels.isNotEmpty()) {
                                    onAction(0)
                                } else {
                                    onOpen()
                                }
                            }
                            .padding(horizontal = 11.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.FastForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cevapla", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandedChargingView(
    activity: LiveActivity.ChargingActivity,
    showDetails: Boolean,
    accent: Color,
    isAnimating: Boolean,
    onOpenBatteryInfo: () -> Unit
) {
    val trLocale = remember { Locale("tr", "TR") }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .iosSpringClickable(pressScale = 0.985f) { onOpenBatteryInfo() }
    ) {
        ChargingRightWaveGlow(
            level = activity.level,
            accentColor = accent,
            isCharging = activity.isCharging,
            isAnimating = isAnimating,
            modifier = Modifier.matchParentSize()
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        "%${activity.level}",
                        color = Color.White,
                        style = TabularNumericStyle.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false
                    )
                }
                val subtitleText = when {
                    activity.isLowBattery && !activity.isCharging -> "Düşük Pil Uyarısı"
                    activity.level >= 100 && activity.isCharging -> "Tam şarj oldu"
                    activity.estimatedChargeTimeMinutes != null && activity.isCharging -> "${activity.estimatedChargeTimeMinutes} dk içinde dolar"
                    activity.isFastCharging -> "Hızlı şarj oluyor"
                    activity.isCharging -> "Şarj oluyor"
                    else -> "Pil Durumu"
                }
                Text(
                    subtitleText,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (showDetails && (activity.estimatedWatts != null || activity.voltageMv != null || activity.temperatureTenthsC != null)) {
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    val topLine = buildList {
                        activity.estimatedWatts?.let { add("%.1f W".format(trLocale, it.toFloat())) }
                        activity.voltageMv?.let { add("%.1f V".format(trLocale, it / 1000f)) }
                    }.joinToString(" • ")
                    if (topLine.isNotEmpty()) {
                        Text(
                            text = topLine,
                            color = Color.White.copy(alpha = 0.94f),
                            style = TabularNumericStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    activity.temperatureTenthsC?.let { temp ->
                        Text(
                            text = "%.1f °C".format(trLocale, temp / 10f),
                            color = Color.White.copy(alpha = 0.78f),
                            style = TabularNumericStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(Color.White.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = "Pil detayları", tint = Color.White.copy(alpha = 0.9f), modifier = Modifier.size(18.dp))
            }
        }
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
    val isWhatsApp = (activity.packageName?.contains("whatsapp", ignoreCase = true) == true) ||
        activity.appName.contains("whatsapp", ignoreCase = true) ||
        activity.subtitle.contains("whatsapp", ignoreCase = true)
    val badgeColor = if (isWhatsApp) Color(0xFF25D366) else Color(0xFF0A84FF)
    val badgeIcon = if (isWhatsApp) Icons.Rounded.ChatBubble else Icons.Rounded.Call
    val avatarBmp = bitmapCache?.get(activity.avatarKey)

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(42.dp)) {
            if (avatarBmp != null && !avatarBmp.isRecycled) {
                Image(
                    bitmap = avatarBmp.asImageBitmap(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(42.dp).clip(CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(badgeColor.copy(alpha = 0.85f), Color(0xFF2C2C2E)))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        extractInitials(activity.callerName),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .align(Alignment.BottomEnd)
                    .background(badgeColor, CircleShape)
                    .border(1.5.dp, Color.Black, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(badgeIcon, contentDescription = null, tint = Color.White, modifier = Modifier.size(9.dp))
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            if (activity.isIncoming) {
                Text(
                    activity.subtitle,
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                LiveElapsedText(activity.startedAtElapsedMs, 0L, isAnimating, accent, 10)
            }
            Text(
                activity.callerName,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (activity.canDecline) {
            IosOverlayIconButton(
                onClick = onDecline,
                modifier = Modifier.size(40.dp).background(Color(0xFFFF3B30), CircleShape)
            ) {
                Icon(Icons.Rounded.CallEnd, "Reddet", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
        if (activity.canAnswer) {
            Spacer(modifier = Modifier.width(8.dp))
            IosOverlayIconButton(
                onClick = onAnswer,
                modifier = Modifier.size(40.dp).background(Color(0xFF34C759), CircleShape)
            ) {
                Icon(Icons.Rounded.Call, "Aç", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun ExpandedFaceIdView(
    activity: LiveActivity.FaceIdActivity,
    isAnimating: Boolean
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AnimatedFaceIdGraphic(
            status = activity.status,
            isAnimating = isAnimating,
            modifier = Modifier.size(92.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            if (activity.status == FaceIdStatus.UNLOCKED) "Face ID" else "Taranıyor...",
            color = Color(0xFF30D158).copy(alpha = 0.92f),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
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
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Kronometre", color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
            LiveElapsedText(activity.startedAtElapsedMs, activity.accumulatedMs, activity.isRunning && isAnimating, accent, 24)
        }
        IosOverlayIconButton(
            onClick = onToggle,
            modifier = Modifier.size(38.dp).background(accent.copy(alpha = 0.25f), CircleShape)
        ) {
            Icon(if (activity.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, "Start/Pause", tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))
        IosOverlayIconButton(
            onClick = onReset,
            modifier = Modifier.size(38.dp).background(Color.White.copy(alpha = 0.14f), CircleShape)
        ) {
            Icon(Icons.Rounded.Refresh, "Reset", tint = Color.White, modifier = Modifier.size(20.dp))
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
    val orange = accent

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .background(orange.copy(alpha = 0.22f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, tint = orange, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = activity.label,
                    color = Color.White.copy(alpha = 0.90f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IsolatedTimerCountdownText(activity = activity, color = orange, isAnimating = isAnimating)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(orange.copy(alpha = 0.24f))
                    .border(0.8.dp, orange.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                    .iosSpringClickable(pressScale = 0.95f) { onToggle() }
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (activity.isRunning) "Duraklat" else "Devam",
                    color = orange,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.14f))
                    .iosSpringClickable(pressScale = 0.95f) { onReset() }
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "İptal",
                    color = Color.White.copy(alpha = 0.90f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }

        IsolatedTimerProgressBar(activity = activity, color = orange, isAnimating = isAnimating)
    }
}

@Composable
private fun IsolatedTimerCountdownText(
    activity: LiveActivity.TimerActivity,
    color: Color,
    isAnimating: Boolean
) {
    var remainingMs by remember(activity.endAtElapsedMs, activity.remainingMsWhenPaused, activity.isRunning) {
        mutableLongStateOf(
            if (activity.isRunning) (activity.endAtElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
            else activity.remainingMsWhenPaused.coerceAtLeast(0L)
        )
    }
    LaunchedEffect(activity.endAtElapsedMs, activity.remainingMsWhenPaused, activity.isRunning, isAnimating) {
        while (activity.isRunning && isAnimating) {
            remainingMs = (activity.endAtElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
            delay(1000L)
        }
    }
    Text(
        text = formatDuration(remainingMs),
        color = color,
        style = TabularNumericStyle.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
        maxLines = 1,
        softWrap = false
    )
}

@Composable
private fun IsolatedTimerProgressBar(
    activity: LiveActivity.TimerActivity,
    color: Color,
    isAnimating: Boolean
) {
    var remainingMs by remember(activity.endAtElapsedMs, activity.remainingMsWhenPaused, activity.isRunning) {
        mutableLongStateOf(
            if (activity.isRunning) (activity.endAtElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
            else activity.remainingMsWhenPaused.coerceAtLeast(0L)
        )
    }
    LaunchedEffect(activity.endAtElapsedMs, activity.remainingMsWhenPaused, activity.isRunning, isAnimating) {
        while (activity.isRunning && isAnimating) {
            remainingMs = (activity.endAtElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
            delay(1000L)
        }
    }
    val progress = (remainingMs.toFloat() / activity.totalDurationMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)

    Canvas(modifier = Modifier.fillMaxWidth().height(6.dp)) {
        val h = size.height
        val trackH = 3.5.dp.toPx()
        val topY = (h - trackH) / 2f
        val cr = CornerRadius(trackH / 2f, trackH / 2f)
        drawRoundRect(
            color = Color.White.copy(alpha = 0.16f),
            topLeft = Offset(0f, topY),
            size = Size(size.width, trackH),
            cornerRadius = cr
        )
        val fillW = (size.width * progress).coerceAtLeast(if (progress > 0f) trackH else 0f)
        if (fillW > 0f) {
            drawRoundRect(
                color = color.copy(alpha = 0.35f),
                topLeft = Offset(0f, 0f),
                size = Size(fillW, h),
                cornerRadius = CornerRadius(h / 2f, h / 2f)
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(listOf(color, Color(0xFFFFD60A))),
                topLeft = Offset(0f, topY),
                size = Size(fillW, trackH),
                cornerRadius = cr
            )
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
        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Hızlı Dock", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            IosOverlayIconButton(onClick = onCollapse, modifier = Modifier.size(26.dp)) {
                Icon(Icons.Rounded.Close, "Close", tint = Color.White.copy(alpha = 0.65f), modifier = Modifier.size(16.dp))
            }
        }
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        if (uiState.ringerState == RingerState.SILENT) Icons.Rounded.NotificationsOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        "Ses", Color(0xFFFF453A)
                    )
                    QuickToolType.CALCULATOR -> Triple(Icons.Rounded.Calculate, "Hesap", Color(0xFF30D158))
                    QuickToolType.NOTES -> Triple(Icons.Rounded.Description, "Not", Color(0xFFBF5AF2))
                    QuickToolType.SCREENSHOT -> Triple(Icons.Rounded.Screenshot, "Ekran", Color(0xFF64D2FF))
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .iosSpringClickable(pressScale = 0.92f) { onQuickToolClick(tool) }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Box(
                        modifier = Modifier.size(38.dp).background(if (isActive) color else color.copy(alpha = 0.22f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, label, tint = if (isActive) Color.Black else color, modifier = Modifier.size(19.dp))
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 10.sp)
                }
            }
        }
        if (settings.quickDockApps.isNotEmpty()) {
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                settings.quickDockApps.forEach { pkg ->
                    val label = remember(pkg) {
                        try {
                            context.packageManager.getApplicationLabel(context.packageManager.getApplicationInfo(pkg, 0)).toString()
                        } catch (_: Throwable) {
                            pkg.substringAfterLast('.')
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(11.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .iosSpringClickable(pressScale = 0.94f) { onLaunchApp(pkg) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                    }
                }
            }
        } else {
            Text(
                "Modüller > Dock kısayolları bölümünden uygulama ekleyebilirsiniz.",
                color = Color.White.copy(alpha = 0.52f), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun navIcon(direction: NavDirection): ImageVector = when (direction) {
    NavDirection.LEFT -> Icons.AutoMirrored.Rounded.ArrowBack
    NavDirection.RIGHT -> Icons.AutoMirrored.Rounded.ArrowForward
    NavDirection.UTURN -> Icons.Rounded.UTurnLeft
    NavDirection.ARRIVED -> Icons.Rounded.Flag
    NavDirection.STRAIGHT -> Icons.Rounded.ArrowUpward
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
        Image(bitmap = bitmap.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(size).clip(shape))
    } else {
        Box(modifier = Modifier.size(size).background(tint.copy(alpha = 0.24f), shape), contentAlignment = Alignment.Center) {
            Icon(fallbackIcon, null, tint = tint, modifier = Modifier.size(size * 0.55f))
        }
    }
}

@Composable
private fun LiveElapsedText(startedAtElapsedMs: Long, baseMs: Long, isRunning: Boolean, color: Color, fontSizeSp: Int = 12) {
    var displayMs by remember(startedAtElapsedMs, baseMs, isRunning) {
        mutableLongStateOf(if (isRunning) baseMs + (SystemClock.elapsedRealtime() - startedAtElapsedMs).coerceAtLeast(0L) else baseMs)
    }
    LaunchedEffect(startedAtElapsedMs, baseMs, isRunning) {
        while (isRunning) {
            displayMs = baseMs + (SystemClock.elapsedRealtime() - startedAtElapsedMs).coerceAtLeast(0L)
            delay(1000L)
        }
    }
    Text(
        formatDuration(displayMs),
        color = color,
        style = TabularNumericStyle.copy(fontSize = fontSizeSp.sp, fontWeight = FontWeight.Bold),
        maxLines = 1,
        softWrap = false
    )
}

@Composable
private fun LiveCountdownText(endAtElapsedMs: Long, pausedRemainingMs: Long, isRunning: Boolean, color: Color, fontSizeSp: Int = 12) {
    var remainingMs by remember(endAtElapsedMs, pausedRemainingMs, isRunning) {
        mutableLongStateOf(if (isRunning) (endAtElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L) else pausedRemainingMs)
    }
    LaunchedEffect(endAtElapsedMs, pausedRemainingMs, isRunning) {
        while (isRunning) {
            remainingMs = (endAtElapsedMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
            delay(1000L)
        }
    }
    Text(
        formatDuration(remainingMs),
        color = color,
        style = TabularNumericStyle.copy(fontSize = fontSizeSp.sp, fontWeight = FontWeight.Bold),
        maxLines = 1,
        softWrap = false
    )
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0) "%d:%02d:%02d".format(hours, minutes, seconds) else "%d:%02d".format(minutes, seconds)
}

private fun formatRelativeTime(timestampMs: Long): String {
    val elapsedSec = ((System.currentTimeMillis() - timestampMs) / 1000L).coerceAtLeast(0L)
    return when {
        elapsedSec < 60L -> "şimdi"
        elapsedSec < 3_600L -> "${elapsedSec / 60L} dk"
        else -> "${elapsedSec / 3_600L} sa"
    }
}

private fun extractInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0].first()}${parts.last().first()}".uppercase()
    }
}

