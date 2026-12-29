package com.auraisland.core.timer

import android.os.SystemClock
import com.auraisland.core.model.LiveActivity
import com.auraisland.core.state.IslandStateEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Event-driven Stopwatch and Countdown Timer controller.
 * Uses elapsedRealtime deltas — no polling loop required!
 * Timer completion is scheduled as a single cancellable coroutine delay.
 */
class StopwatchTimerController(
    private val stateEngine: IslandStateEngine,
    private val scope: CoroutineScope,
    private val elapsedRealtimeProvider: () -> Long = { SystemClock.elapsedRealtime() }
) {
    private var stopwatch = LiveActivity.StopwatchActivity(
        startedAtElapsedMs = 0L,
        accumulatedMs = 0L,
        isRunning = false
    )
    private var stopwatchActive = false

    private var timer: LiveActivity.TimerActivity? = null
    private var timerCompletionJob: Job? = null

    @Synchronized
    fun toggleStopwatch() {
        if (!stopwatchActive || !stopwatch.isRunning) {
            startStopwatch()
        } else {
            pauseStopwatch()
        }
    }

    @Synchronized
    fun startStopwatch() {
        val now = elapsedRealtimeProvider()
        stopwatchActive = true
        stopwatch = stopwatch.copy(
            startedAtElapsedMs = now,
            isRunning = true,
            timestampMs = System.currentTimeMillis()
        )
        stateEngine.postActivity(stopwatch)
    }

    @Synchronized
    fun pauseStopwatch() {
        if (!stopwatchActive || !stopwatch.isRunning) return
        val now = elapsedRealtimeProvider()
        val elapsed = (now - stopwatch.startedAtElapsedMs).coerceAtLeast(0L)
        stopwatch = stopwatch.copy(
            accumulatedMs = stopwatch.accumulatedMs + elapsed,
            isRunning = false,
            timestampMs = System.currentTimeMillis()
        )
        stateEngine.postActivity(stopwatch)
    }

    @Synchronized
    fun lapStopwatch() {
        if (!stopwatchActive) return
        val total = currentStopwatchMs()
        stopwatch = stopwatch.copy(
            laps = (listOf(total) + stopwatch.laps).take(10),
            timestampMs = System.currentTimeMillis()
        )
        stateEngine.postActivity(stopwatch)
    }

    @Synchronized
    fun resetStopwatch() {
        stopwatchActive = false
        stopwatch = LiveActivity.StopwatchActivity(
            startedAtElapsedMs = 0L,
            accumulatedMs = 0L,
            isRunning = false
        )
        stateEngine.removeActivity("stopwatch")
    }

    fun currentStopwatchMs(): Long {
        if (!stopwatchActive) return 0L
        return if (stopwatch.isRunning) {
            stopwatch.accumulatedMs + (elapsedRealtimeProvider() - stopwatch.startedAtElapsedMs).coerceAtLeast(0L)
        } else {
            stopwatch.accumulatedMs
        }
    }

    @Synchronized
    fun startTimer(durationMs: Long, label: String = "Zamanlayıcı") {
        val safeDuration = durationMs.coerceAtLeast(1_000L)
        val now = elapsedRealtimeProvider()
        val endAt = now + safeDuration
        val activity = LiveActivity.TimerActivity(
            label = label,
            endAtElapsedMs = endAt,
            totalDurationMs = safeDuration,
            remainingMsWhenPaused = safeDuration,
            isRunning = true
        )
        timer = activity
        stateEngine.postActivity(activity)
        scheduleTimerCompletion(safeDuration)
    }

    @Synchronized
    fun toggleTimerPause() {
        val current = timer ?: (stateEngine.getActivity("timer") as? LiveActivity.TimerActivity) ?: return
        val now = elapsedRealtimeProvider()
        if (current.isRunning) {
            timerCompletionJob?.cancel()
            val remaining = (current.endAtElapsedMs - now).coerceAtLeast(0L)
            val paused = current.copy(
                remainingMsWhenPaused = remaining,
                isRunning = false,
                timestampMs = System.currentTimeMillis()
            )
            timer = paused
            stateEngine.postActivity(paused)
        } else {
            val remaining = current.remainingMsWhenPaused.coerceAtLeast(1_000L)
            val resumed = current.copy(
                endAtElapsedMs = now + remaining,
                isRunning = true,
                timestampMs = System.currentTimeMillis()
            )
            timer = resumed
            stateEngine.postActivity(resumed)
            scheduleTimerCompletion(remaining)
        }
    }

    @Synchronized
    fun resetTimer() {
        timerCompletionJob?.cancel()
        timer = null
        stateEngine.removeActivity("timer")
    }

    private fun scheduleTimerCompletion(delayMs: Long) {
        timerCompletionJob?.cancel()
        timerCompletionJob = scope.launch {
            delay(delayMs)
            val completed = timer?.copy(
                remainingMsWhenPaused = 0L,
                isRunning = false,
                label = "Süre Doldu!",
                timestampMs = System.currentTimeMillis()
            ) ?: return@launch
            timer = completed
            stateEngine.postActivity(completed, autoDismissAfterMs = 8_000L, autoExpand = true)
        }
    }
}
