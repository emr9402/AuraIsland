package com.auraisland.core.state

import com.auraisland.core.model.IslandMode
import com.auraisland.core.model.IslandUiState
import com.auraisland.core.model.LiveActivity
import com.auraisland.core.model.RingerState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Pure Kotlin, completely event-driven state engine for AuraIsland v2.0.
 * Zero polling loops: transient activities and auto-collapse schedule single cancellable coroutines.
 */
class IslandStateEngine(
    private val scope: CoroutineScope,
    private val autoCollapseSecondsProvider: () -> Int = { 6 },
    private val flashlightModuleEnabledProvider: () -> Boolean = { true }
) {
    private val activities = LinkedHashMap<String, LiveActivity>()
    private val transientJobs = HashMap<String, Job>()
    private var autoCollapseJob: Job? = null
    private var preferredPrimaryId: String? = null
    private var isExpanded: Boolean = false
    private var showOnLockScreen: Boolean = true

    private val _uiState = MutableStateFlow(IslandUiState())
    val uiState: StateFlow<IslandUiState> = _uiState.asStateFlow()

    @Synchronized
    fun postActivity(
        activity: LiveActivity,
        autoDismissAfterMs: Long? = null,
        autoExpand: Boolean = false
    ) {
        activities[activity.id] = activity
        cancelTransientJob(activity.id)

        if (autoExpand) {
            isExpanded = true
            preferredPrimaryId = activity.id
            scheduleAutoCollapse()
        }

        if (autoDismissAfterMs != null && autoDismissAfterMs > 0L) {
            transientJobs[activity.id] = scope.launch {
                delay(autoDismissAfterMs)
                dismissActivity(activity.id)
            }
        }

        recomputeState()
    }

    @Synchronized
    fun removeActivity(id: String) {
        cancelTransientJob(id)
        if (activities.remove(id) != null) {
            if (preferredPrimaryId == id) preferredPrimaryId = null
            if (activities.isEmpty()) {
                isExpanded = false
                cancelAutoCollapse()
            }
            recomputeState()
        }
    }

    @Synchronized
    fun dismissActivity(id: String) {
        cancelTransientJob(id)
        val removed = activities.remove(id) ?: return
        if (preferredPrimaryId == id) preferredPrimaryId = null
        if (removed is LiveActivity.QuickDockActivity || activities.isEmpty()) {
            isExpanded = false
            cancelAutoCollapse()
        }
        recomputeState()
    }

    @Synchronized
    fun clearByPrefix(prefix: String) {
        val toRemove = activities.keys.filter { it.startsWith(prefix) }
        if (toRemove.isEmpty()) return
        toRemove.forEach {
            cancelTransientJob(it)
            activities.remove(it)
            if (preferredPrimaryId == it) preferredPrimaryId = null
        }
        if (activities.isEmpty()) {
            isExpanded = false
            cancelAutoCollapse()
        }
        recomputeState()
    }

    @Synchronized
    fun clearAllActivities() {
        transientJobs.values.forEach { it.cancel() }
        transientJobs.clear()
        cancelAutoCollapse()
        activities.clear()
        preferredPrimaryId = null
        isExpanded = false
        _uiState.value = _uiState.value.copy(isInlineReplyFocused = false)
        recomputeState()
    }

    @Synchronized
    fun postMultiActivityBundle(bundle: List<LiveActivity>, autoDismissAfterMs: Long? = null) {
        clearAllActivities()
        bundle.forEach { act ->
            activities[act.id] = act
            if (autoDismissAfterMs != null && autoDismissAfterMs > 0L) {
                transientJobs[act.id] = scope.launch {
                    delay(autoDismissAfterMs)
                    dismissActivity(act.id)
                }
            }
        }
        isExpanded = false
        recomputeState()
    }

    @Synchronized
    fun expand() {
        if (activities.isEmpty()) {
            openQuickDock()
            return
        }
        isExpanded = true
        scheduleAutoCollapse()
        recomputeState()
    }

    @Synchronized
    fun collapse() {
        cancelAutoCollapse()
        activities.remove("quick_dock")
        isExpanded = false
        _uiState.value = _uiState.value.copy(isInlineReplyFocused = false)
        recomputeState()
    }

    @Synchronized
    fun toggleExpand() {
        if (isExpanded) collapse() else expand()
    }

    @Synchronized
    fun resetAutoCollapseTimer() {
        if (isExpanded) {
            scheduleAutoCollapse()
        }
    }

    @Synchronized
    fun openQuickDock() {
        activities["quick_dock"] = LiveActivity.QuickDockActivity()
        preferredPrimaryId = "quick_dock"
        isExpanded = true
        scheduleAutoCollapse()
        recomputeState()
    }

    @Synchronized
    fun swapPrimaryAndSecondary() {
        val sorted = sortedActivities()
        if (sorted.size < 2) return
        preferredPrimaryId = sorted[1].id
        if (isExpanded) scheduleAutoCollapse()
        recomputeState()
    }

    @Synchronized
    fun cycleActivity(delta: Int) {
        val stable = stableOrderedActivities()
        if (stable.size < 2) return
        val currentId = _uiState.value.primaryActivity?.id ?: preferredPrimaryId ?: stable.first().id
        val idx = stable.indexOfFirst { it.id == currentId }.takeIf { it >= 0 } ?: 0
        val nextIdx = ((idx + delta) % stable.size + stable.size) % stable.size
        preferredPrimaryId = stable[nextIdx].id
        if (isExpanded) scheduleAutoCollapse()
        recomputeState()
    }

    @Synchronized
    fun selectActivity(id: String) {
        if (!activities.containsKey(id)) return
        preferredPrimaryId = id
        if (isExpanded) scheduleAutoCollapse()
        recomputeState()
    }

    @Synchronized
    fun setScreenOn(screenOn: Boolean) {
        if (!screenOn) {
            isExpanded = false
            cancelAutoCollapse()
            activities.remove("quick_dock")
        }
        _uiState.value = _uiState.value.copy(isScreenOn = screenOn, isInlineReplyFocused = false)
        recomputeState()
    }

    @Synchronized
    fun setFullscreenSuppressed(suppressed: Boolean) {
        if (suppressed) {
            isExpanded = false
            cancelAutoCollapse()
        }
        _uiState.value = _uiState.value.copy(isFullscreenSuppressed = suppressed)
        recomputeState()
    }

    @Synchronized
    fun setShadeSuppressed(suppressed: Boolean) {
        if (suppressed) {
            isExpanded = false
            cancelAutoCollapse()
        }
        _uiState.value = _uiState.value.copy(isShadeSuppressed = suppressed)
        recomputeState()
    }

    @Synchronized
    fun setSystemChipSuppressed(suppressed: Boolean) {
        if (suppressed) {
            isExpanded = false
            cancelAutoCollapse()
        }
        _uiState.value = _uiState.value.copy(isSystemChipSuppressed = suppressed)
        recomputeState()
    }

    @Synchronized
    fun setLocked(locked: Boolean, allowOnLockScreen: Boolean = showOnLockScreen) {
        showOnLockScreen = allowOnLockScreen
        _uiState.value = _uiState.value.copy(isLocked = locked)
        recomputeState()
    }

    @Synchronized
    fun setInlineReplyFocused(focused: Boolean) {
        _uiState.value = _uiState.value.copy(isInlineReplyFocused = focused)
        if (focused) {
            cancelAutoCollapse()
        } else if (isExpanded) {
            scheduleAutoCollapse()
        }
    }

    @Synchronized
    fun setReduceMotion(reduce: Boolean) {
        _uiState.value = _uiState.value.copy(reduceMotion = reduce)
    }

    @Synchronized
    fun triggerIdlePulse() {
        _uiState.value = _uiState.value.copy(idlePulseNonce = System.nanoTime())
    }

    @Synchronized
    fun setOverlayEnabled(enabled: Boolean) {
        if (!enabled) {
            isExpanded = false
            cancelAutoCollapse()
        }
        _uiState.value = _uiState.value.copy(isOverlayEnabled = enabled)
        recomputeState()
    }

    @Synchronized
    fun setTorchOn(on: Boolean) {
        setTorchState(on = on, level = if (on) 3 else 0, supportsVariableStrength = true)
    }

    @Synchronized
    fun setTorchState(on: Boolean, level: Int = if (on) 3 else 0, supportsVariableStrength: Boolean = true) {
        val clamped = if (on) level.coerceIn(1, 5) else 0
        _uiState.value = _uiState.value.copy(isTorchOn = on, torchLevel = clamped)
        if (flashlightModuleEnabledProvider()) {
            if (on) {
                activities["flashlight"] = LiveActivity.FlashlightActivity(
                    isOn = true,
                    level = clamped,
                    supportsVariableStrength = supportsVariableStrength
                )
            } else {
                activities.remove("flashlight")
                if (preferredPrimaryId == "flashlight") preferredPrimaryId = null
            }
            recomputeState()
        }
    }

    @Synchronized
    fun toggleRecordingPause(elapsedNowMs: Long) {
        val rec = activities["recording"] as? LiveActivity.RecordingActivity ?: return
        val updated = if (!rec.isPaused) {
            rec.copy(
                accumulatedMs = rec.accumulatedMs + (elapsedNowMs - rec.startedAtElapsedMs).coerceAtLeast(0L),
                isPaused = true
            )
        } else {
            rec.copy(
                startedAtElapsedMs = elapsedNowMs,
                isPaused = false
            )
        }
        activities["recording"] = updated
        if (isExpanded) scheduleAutoCollapse()
        recomputeState()
    }

    @Synchronized
    fun stopRecording() {
        dismissActivity("recording")
    }

    @Synchronized
    fun exitNavigation() {
        dismissActivity("navigation")
    }

    @Synchronized
    fun setRingerState(ringerState: RingerState) {
        _uiState.value = _uiState.value.copy(ringerState = ringerState)
    }

    @Synchronized
    fun currentActivitiesCount(): Int = activities.size

    @Synchronized
    fun getActivity(id: String): LiveActivity? = activities[id]

    private fun scheduleAutoCollapse() {
        cancelAutoCollapse()
        if (_uiState.value.isInlineReplyFocused) return
        val seconds = autoCollapseSecondsProvider()
        if (seconds <= 0) return
        autoCollapseJob = scope.launch {
            delay(seconds * 1_000L)
            synchronized(this@IslandStateEngine) {
                if (!_uiState.value.isInlineReplyFocused && isExpanded) {
                    collapse()
                }
            }
        }
    }

    private fun cancelAutoCollapse() {
        autoCollapseJob?.cancel()
        autoCollapseJob = null
    }

    private fun cancelTransientJob(id: String) {
        transientJobs.remove(id)?.cancel()
    }

    private fun stableOrderedActivities(): List<LiveActivity> {
        return activities.values.sortedWith(
            compareByDescending<LiveActivity> { it.priority }
                .thenByDescending { it.timestampMs }
                .thenBy { it.id }
        )
    }

    private fun sortedActivities(): List<LiveActivity> {
        return activities.values.sortedWith(
            compareByDescending<LiveActivity> {
                if (it.id == preferredPrimaryId) Int.MAX_VALUE else it.priority
            }.thenByDescending { it.timestampMs }
                .thenBy { it.id }
        )
    }

    private fun recomputeState() {
        val current = _uiState.value
        val sorted = sortedActivities()
        val stable = stableOrderedActivities()
        val primary = sorted.getOrNull(0)
        val secondary = sorted.getOrNull(1)

        val lockHidden = current.isLocked && !showOnLockScreen
        val suppressed = !current.isScreenOn ||
            !current.isOverlayEnabled ||
            current.isFullscreenSuppressed ||
            current.isShadeSuppressed ||
            current.isSystemChipSuppressed ||
            lockHidden

        val computedMode = when {
            suppressed -> IslandMode.IDLE
            primary == null -> IslandMode.IDLE
            isExpanded -> IslandMode.EXPANDED
            secondary != null && primary.isPersistent && secondary.isPersistent -> IslandMode.MINIMAL
            else -> IslandMode.COMPACT
        }

        _uiState.value = current.copy(
            mode = computedMode,
            primaryActivity = primary,
            secondaryActivity = secondary,
            activeActivities = stable
        )
    }
}
