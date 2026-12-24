package com.oanatopan.artproject.sumar.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Plays one [AudioTrack] at a time.
 *
 * - Android: `ExoAudioPlayer` (Media3 ExoPlayer).
 * - iOS: `IosAudioPlayer` (AVAudioPlayer).
 * - Previews: [PreviewAudioPlayer], a clock with no sound.
 *
 * Use it from the main thread only. [state] changes on every event, and a few times a second while
 * playing so the progress line moves; the UI just collects it.
 */
interface AudioPlayer {
    val state: StateFlow<PlaybackState>

    /**
     * Replaces whatever is loaded with [track], paused at [startAtMillis].
     *
     * With [looping], the track starts again from the beginning each time it reaches the end, for
     * as long as it plays: it never reaches [PlaybackStatus.Ended]. For the sound loops.
     */
    fun load(track: AudioTrack, startAtMillis: Long = 0, looping: Boolean = false)

    /** From the current position, or from the start if the track had ended. */
    fun play()

    fun pause()

    fun seekTo(millis: Long)

    /**
     * How loud it plays: 0 = silent, 1 = as recorded (the default). A plain gain, so 0.5 is half
     * the amplitude (about −6 dB). Kept from one [load] to the next. For a smooth change, see
     * [fadeTo].
     */
    var volume: Float

    /** Frees the platform player. This instance can't be used again. */
    fun release()
}

/** A snapshot of an [AudioPlayer]. */
data class PlaybackState(
    /** What's loaded; null before the first [AudioPlayer.load]. */
    val track: AudioTrack? = null,
    val status: PlaybackStatus = PlaybackStatus.Idle,
    val isPlaying: Boolean = false,
    val positionMillis: Long = 0,
    /** 0 until the file has been opened. */
    val durationMillis: Long = 0,
)

enum class PlaybackStatus {
    /** Nothing loaded yet. */
    Idle,

    /** Opening the file. */
    Loading,

    /** Playing or paused somewhere inside the track. */
    Ready,

    /** Played to the end. Never for a track loaded with `looping`. */
    Ended,

    /** The file is missing or can't be decoded. */
    Error,
}

/** Makes a new [AudioPlayer]. Each platform's entry point (MainActivity, MainViewController) supplies one. */
fun interface AudioPlayerFactory {
    fun create(): AudioPlayer
}

/**
 * A player that lives exactly as long as the calling composable: created on first composition,
 * released when it leaves. [factory] is read once.
 */
@Composable
fun rememberAudioPlayer(factory: AudioPlayerFactory): AudioPlayer {
    val player = remember { factory.create() }
    DisposableEffect(player) { onDispose { player.release() } }
    return player
}

/** How often [AudioPlayer.state] is refreshed while playing. */
internal const val PositionTickMillis = 250L

/**
 * Neither ExoPlayer nor AVAudioPlayer reports its position as it moves, so the platform players
 * call [tick] a few times a second while [update] says audio is playing, and not otherwise.
 */
internal class PositionTicker(private val scope: CoroutineScope, private val tick: () -> Unit) {
    private var job: Job? = null

    fun update(isPlaying: Boolean) {
        if (!isPlaying) {
            job?.cancel()
        } else if (job?.isActive != true) {
            job = scope.launch {
                while (true) {
                    delay(PositionTickMillis)
                    tick()
                }
            }
        }
    }
}
