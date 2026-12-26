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
 * Pure Kotlin, completely event-driven state engine for AuraIsland.
 * Zero polling loops: transient activities schedule a single cancellable coroutine delay.
 */
class IslandStateEngine(
    private val scope: CoroutineScope
) {
    private val activities = LinkedHashMap<String, LiveActivity>()
    private val transientJobs = HashMap<String, Job>()
    private var preferredPrimaryId: String? = null
    private var isExpanded: Boolean = false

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
            if (preferredPrimaryId == id) {
                preferredPrimaryId = null
            }
            if (activities.isEmpty()) {
                isExpanded = false
            }
            recomputeState()
        }
    }

    @Synchronized
    fun dismissActivity(id: String) {
        cancelTransientJob(id)
        val removed = activities.remove(id) ?: return
        if (preferredPrimaryId == id) {
            preferredPrimaryId = null
        }
        if (removed is LiveActivity.QuickDockActivity || activities.isEmpty()) {
            isExpanded = false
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
        if (activities.isEmpty()) isExpanded = false
        recomputeState()
    }

    @Synchronized
    fun expand() {
        if (activities.isEmpty()) {
            openQuickDock()
            return
        }
        isExpanded = true
        recomputeState()
    }

    @Synchronized
    fun collapse() {
        if (activities.containsKey("quick_dock")) {
            activities.remove("quick_dock")
        }
        isExpanded = false
        recomputeState()
    }

    @Synchronized
    fun toggleExpand() {
        if (isExpanded) collapse() else expand()
    }

    @Synchronized
    fun openQuickDock() {
        activities["quick_dock"] = LiveActivity.QuickDockActivity()
        preferredPrimaryId = "quick_dock"
        isExpanded = true
        recomputeState()
    }

    @Synchronized
    fun swapPrimaryAndSecondary() {
        val sorted = sortedActivities()
        if (sorted.size < 2) return
        val currentSecond = sorted[1]
        preferredPrimaryId = currentSecond.id
        recomputeState()
    }

    @Synchronized
    fun setScreenOn(screenOn: Boolean) {
        if (!screenOn) {
            isExpanded = false
            activities.remove("quick_dock")
        }
        _uiState.value = _uiState.value.copy(isScreenOn = screenOn)
        recomputeState()
    }

    @Synchronized
    fun setFullscreenSuppressed(suppressed: Boolean) {
        if (suppressed) {
            isExpanded = false
        }
        _uiState.value = _uiState.value.copy(isFullscreenSuppressed = suppressed)
        recomputeState()
    }

    @Synchronized
    fun setOverlayEnabled(enabled: Boolean) {
        if (!enabled) {
            isExpanded = false
        }
        _uiState.value = _uiState.value.copy(isOverlayEnabled = enabled)
        recomputeState()
    }

    @Synchronized
    fun setTorchOn(on: Boolean) {
        _uiState.value = _uiState.value.copy(isTorchOn = on)
    }

    @Synchronized
    fun setRingerState(ringerState: RingerState) {
        _uiState.value = _uiState.value.copy(ringerState = ringerState)
    }

    @Synchronized
    fun currentActivitiesCount(): Int = activities.size

    @Synchronized
    fun getActivity(id: String): LiveActivity? = activities[id]

    private fun cancelTransientJob(id: String) {
        transientJobs.remove(id)?.cancel()
    }

    private fun sortedActivities(): List<LiveActivity> {
        return activities.values.sortedWith(
            compareByDescending<LiveActivity> {
                if (it.id == preferredPrimaryId) Int.MAX_VALUE else it.priority
            }.thenByDescending { it.timestampMs }
        )
    }

    private fun recomputeState() {
        val current = _uiState.value
        val sorted = sortedActivities()
        val primary = sorted.getOrNull(0)
        val secondary = sorted.getOrNull(1)

        val computedMode = when {
            !current.isScreenOn || !current.isOverlayEnabled || current.isFullscreenSuppressed -> IslandMode.IDLE
            primary == null -> IslandMode.IDLE
            isExpanded -> IslandMode.EXPANDED
            secondary != null && primary.isPersistent && secondary.isPersistent -> IslandMode.MINIMAL
            else -> IslandMode.COMPACT
        }

        _uiState.value = current.copy(
            mode = computedMode,
            primaryActivity = primary,
            secondaryActivity = secondary
        )
    }
}
