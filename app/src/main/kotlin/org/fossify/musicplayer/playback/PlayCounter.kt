package org.fossify.musicplayer.playback

import android.content.Context
import android.os.Handler
import android.os.SystemClock
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.musicplayer.extensions.audioHelper
import org.fossify.musicplayer.extensions.config
import org.fossify.musicplayer.extensions.toTrack
import kotlin.math.max
import kotlin.math.min

private const val REQUIRED_LISTENING_MS = 30_000L

/**
 * Adds a song to the play history once 30 seconds of it (or half of a shorter song) have been heard,
 * so that skipped songs don't count.
 */
internal class PlayCounter(private val context: Context, private val player: Player) : Player.Listener {
    private val handler = Handler(player.applicationLooper)
    private val countPlay = Runnable { countPlay() }

    private var mediaItem: MediaItem? = null
    private var isCounted = false
    private var listenedMs = 0L
    private var playingSince: Long? = null
    private var speed = 1f

    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        val startsMidway = reason == Player.MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED && player.currentPosition > 0
        if (startsMidway && mediaItem?.mediaId == this.mediaItem?.mediaId) {
            // the queue was reloaded while this song was playing
            this.mediaItem = mediaItem
        } else {
            // continuing a song after the player was closed is not a new play
            val isAlreadyCounted = startsMidway && mediaItem?.mediaId == context.config.countedMediaId
            startListening(mediaItem, isAlreadyCounted)
        }
    }

    override fun onPositionDiscontinuity(
        oldPosition: Player.PositionInfo,
        newPosition: Player.PositionInfo,
        reason: Int
    ) {
        val isRestarted = reason == Player.DISCONTINUITY_REASON_SEEK &&
            oldPosition.mediaItemIndex == newPosition.mediaItemIndex &&
            newPosition.positionMs == 0L

        if (isRestarted && isCounted) {
            startListening(mediaItem, isAlreadyCounted = false)
        }
    }

    override fun onEvents(player: Player, events: Player.Events) {
        handler.removeCallbacks(countPlay)
        playingSince?.let { listenedMs += ((SystemClock.elapsedRealtime() - it) * speed).toLong() }
        playingSince = null

        if (player.isPlaying && !isCounted) {
            speed = player.playbackParameters.speed
            playingSince = SystemClock.elapsedRealtime()
            val remainingMs = (getRequiredListeningMs() - listenedMs) / speed
            handler.postDelayed(countPlay, max(remainingMs.toLong(), 0L))
        }
    }

    fun release() = handler.removeCallbacks(countPlay)

    private fun startListening(mediaItem: MediaItem?, isAlreadyCounted: Boolean) {
        this.mediaItem = mediaItem
        isCounted = isAlreadyCounted
        if (!isAlreadyCounted) {
            context.config.countedMediaId = ""
        }

        listenedMs = 0L
        playingSince = null
    }

    private fun getRequiredListeningMs(): Long {
        val duration = player.duration
        return if (duration == C.TIME_UNSET) REQUIRED_LISTENING_MS else min(REQUIRED_LISTENING_MS, duration / 2)
    }

    private fun countPlay() {
        isCounted = true
        context.config.countedMediaId = mediaItem?.mediaId.orEmpty()
        val track = mediaItem?.toTrack() ?: return
        ensureBackgroundThread {
            context.audioHelper.addToPlayHistory(track)
        }
    }
}
