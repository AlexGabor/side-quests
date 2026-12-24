package com.oanatopan.artproject.sumar.audio

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.jetbrains.compose.resources.ExperimentalResourceApi

/**
 * [AudioPlayer] on Media3's ExoPlayer.
 *
 * The recordings sit in the APK's assets; `Res.getUri` gives `file:///android_asset/…`, which
 * ExoPlayer's default data source reads directly.
 *
 * It takes audio focus as speech: a phone call or another app's audio pauses it. Unplugging
 * headphones pauses it too, so the guide never suddenly plays out loud in a gallery.
 *
 * A looping track repeats through ExoPlayer's `REPEAT_MODE_ONE`, which queues the next round before
 * the current one ends. The volume is ExoPlayer's own (a gain on its output).
 */
class ExoAudioPlayer(context: Context) : AudioPlayer {
    private val exo = ExoPlayer.Builder(context)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
                .build(),
            /* handleAudioFocus = */ true,
        )
        .setHandleAudioBecomingNoisy(true)
        .build()

    private val scope = MainScope()
    private val ticker = PositionTicker(scope, ::publish)
    private var track: AudioTrack? = null
    private val mutableState = MutableStateFlow(PlaybackState())
    override val state: StateFlow<PlaybackState> = mutableState.asStateFlow()

    init {
        exo.addListener(
            object : Player.Listener {
                override fun onEvents(player: Player, events: Player.Events) = publish()
            },
        )
    }

    override var volume: Float
        get() = exo.volume
        set(value) {
            exo.volume = value.coerceIn(0f, 1f)
        }

    @OptIn(ExperimentalResourceApi::class)
    override fun load(track: AudioTrack, startAtMillis: Long, looping: Boolean) {
        this.track = track
        exo.playWhenReady = false
        exo.repeatMode = if (looping) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
        exo.setMediaItem(MediaItem.fromUri(Res.getUri(track.resourcePath)), startAtMillis.coerceAtLeast(0))
        exo.prepare()
        publish()
    }

    override fun play() {
        if (exo.playbackState == Player.STATE_ENDED) exo.seekTo(0)
        exo.play()
    }

    override fun pause() = exo.pause()

    override fun seekTo(millis: Long) {
        exo.seekTo(millis.coerceAtLeast(0))
        // currentPosition is already the new spot; publish now (as iOS does) so the knob doesn't
        // flick back to the old one for a frame before onEvents arrives.
        publish()
    }

    override fun release() {
        scope.cancel()
        exo.release()
    }

    private fun publish() {
        mutableState.value = PlaybackState(
            track = track,
            status = when {
                track == null -> PlaybackStatus.Idle
                exo.playerError != null -> PlaybackStatus.Error
                exo.playbackState == Player.STATE_READY -> PlaybackStatus.Ready
                exo.playbackState == Player.STATE_ENDED -> PlaybackStatus.Ended
                else -> PlaybackStatus.Loading
            },
            isPlaying = exo.isPlaying,
            positionMillis = exo.currentPosition,
            durationMillis = exo.duration.takeIf { it != C.TIME_UNSET } ?: 0,
        )
        ticker.update(exo.isPlaying)
    }
}
