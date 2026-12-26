package com.auraisland.media

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.auraisland.core.cache.BitmapLruCache
import com.auraisland.core.color.ColorExtractor
import com.auraisland.core.state.IslandStateEngine

/**
 * Fully event-driven MediaSession monitor using MediaSessionManager.OnActiveSessionsChangedListener
 * and per-controller MediaController.Callback. Zero polling!
 */
class MediaSessionMonitor(
    private val context: Context,
    private val stateEngine: IslandStateEngine,
    private val bitmapCache: BitmapLruCache,
    private val isEnabledProvider: () -> Boolean,
    private val keepWhenPausedProvider: () -> Boolean = { true }
) {
    private val sessionManager: MediaSessionManager? =
        context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private var notificationListenerComponent: ComponentName? = null
    private var activeControllers: List<MediaController> = emptyList()
    private var currentController: MediaController? = null
    private val registeredCallbacks = HashMap<MediaController, MediaController.Callback>()
    private var lastArtKey: String? = null
    private var isStarted = false

    private val sessionsChangedListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        handleSessionsChanged(controllers.orEmpty())
    }

    fun start(listenerComponent: ComponentName) {
        notificationListenerComponent = listenerComponent
        if (isStarted) {
            refreshSessions()
            return
        }
        val manager = sessionManager ?: return
        try {
            manager.addOnActiveSessionsChangedListener(sessionsChangedListener, listenerComponent, mainHandler)
            isStarted = true
            handleSessionsChanged(manager.getActiveSessions(listenerComponent))
        } catch (_: SecurityException) {
            // Notification listener permission not yet granted
            isStarted = false
        } catch (_: Throwable) {
            isStarted = false
        }
    }

    fun refreshSessions() {
        val manager = sessionManager ?: return
        val component = notificationListenerComponent ?: return
        try {
            if (!isStarted) {
                manager.addOnActiveSessionsChangedListener(sessionsChangedListener, component, mainHandler)
                isStarted = true
            }
            handleSessionsChanged(manager.getActiveSessions(component))
        } catch (_: SecurityException) {
            // Ignored until permission is granted
        } catch (_: Throwable) {
            // Ignore vendor-specific MediaSession quirks
        }
    }

    fun stop() {
        if (isStarted) {
            try {
                sessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener)
            } catch (_: Throwable) {
            }
            isStarted = false
        }
        unregisterAllControllerCallbacks()
        activeControllers = emptyList()
        currentController = null
    }

    fun playPause() {
        val controller = currentController ?: return
        val state = controller.playbackState?.state ?: return
        try {
            if (state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING) {
                controller.transportControls.pause()
            } else {
                controller.transportControls.play()
            }
        } catch (_: Throwable) {
        }
    }

    fun skipNext() {
        try {
            currentController?.transportControls?.skipToNext()
        } catch (_: Throwable) {
        }
    }

    fun skipPrevious() {
        try {
            currentController?.transportControls?.skipToPrevious()
        } catch (_: Throwable) {
        }
    }

    fun seekTo(positionMs: Long) {
        try {
            currentController?.transportControls?.seekTo(positionMs.coerceAtLeast(0L))
        } catch (_: Throwable) {
        }
    }

    fun openCurrentMediaApp(): Boolean {
        val controller = currentController ?: return false
        return try {
            val sessionIntent = controller.sessionActivity
            if (sessionIntent != null) {
                sessionIntent.send()
                true
            } else {
                val launch = context.packageManager.getLaunchIntentForPackage(controller.packageName)
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(launch)
                    true
                } else {
                    false
                }
            }
        } catch (_: Throwable) {
            false
        }
    }

    private fun handleSessionsChanged(controllers: List<MediaController>) {
        unregisterAllControllerCallbacks()
        activeControllers = controllers

        controllers.forEach { controller ->
            val cb = object : MediaController.Callback() {
                override fun onPlaybackStateChanged(state: PlaybackState?) {
                    selectAndPublishBestController()
                }

                override fun onMetadataChanged(metadata: MediaMetadata?) {
                    selectAndPublishBestController()
                }

                override fun onSessionDestroyed() {
                    refreshSessions()
                }
            }
            registeredCallbacks[controller] = cb
            try {
                controller.registerCallback(cb, mainHandler)
            } catch (_: Throwable) {
            }
        }

        selectAndPublishBestController()
    }

    private fun unregisterAllControllerCallbacks() {
        registeredCallbacks.forEach { (controller, cb) ->
            try {
                controller.unregisterCallback(cb)
            } catch (_: Throwable) {
            }
        }
        registeredCallbacks.clear()
    }

    private fun selectAndPublishBestController() {
        if (!isEnabledProvider()) {
            stateEngine.removeActivity("media")
            return
        }

        val best = activeControllers
            .filter { !it.packageName.equals(context.packageName, ignoreCase = true) }
            .maxByOrNull { controller ->
                val st = controller.playbackState?.state ?: PlaybackState.STATE_NONE
                MediaSessionMapper.selectPreferredPlaybackStatePriority(st)
            }

        if (best == null) {
            currentController = null
            stateEngine.removeActivity("media")
            return
        }

        val state = best.playbackState
        val stateCode = state?.state ?: PlaybackState.STATE_NONE
        if (stateCode == PlaybackState.STATE_STOPPED || stateCode == PlaybackState.STATE_NONE) {
            currentController = null
            stateEngine.removeActivity("media")
            return
        }

        currentController = best
        val metadata = best.metadata
        val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)
        val duration = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L
        val rawArt: Bitmap? = metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)

        var artKey: String? = null
        var cachedBitmap: Bitmap? = null
        if (rawArt != null && !rawArt.isRecycled) {
            val key = "media_art_${best.packageName}_${title.orEmpty().hashCode()}"
            cachedBitmap = bitmapCache.put(key, rawArt)
            artKey = key
            if (lastArtKey != null && lastArtKey != key) {
                bitmapCache.remove(lastArtKey)
            }
            lastArtKey = key
        }

        val dominantColor = ColorExtractor.extractDominantColor(
            bitmap = cachedBitmap,
            packageName = best.packageName,
            preferBitmapOverBrand = cachedBitmap != null
        )

        val position = state?.position ?: 0L
        val updatedAt = state?.lastPositionUpdateTime?.takeIf { it > 0L } ?: SystemClock.elapsedRealtime()
        val isPlaying = stateCode == PlaybackState.STATE_PLAYING

        val activity = MediaSessionMapper.toMediaActivity(
            RawMediaSnapshot(
                packageName = best.packageName,
                title = title,
                artist = artist,
                albumArtKey = artKey,
                isPlaying = isPlaying,
                durationMs = duration,
                positionMs = position,
                positionUpdatedAtElapsedMs = updatedAt,
                dominantColorArgb = dominantColor
            )
        )

        if (activity != null) {
            val autoDismiss = if (!isPlaying && !keepWhenPausedProvider()) 15_000L else null
            stateEngine.postActivity(activity, autoDismissAfterMs = autoDismiss)
        } else {
            stateEngine.removeActivity("media")
        }
    }
}
