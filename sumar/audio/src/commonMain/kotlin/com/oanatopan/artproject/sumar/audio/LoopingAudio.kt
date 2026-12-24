package com.oanatopan.artproject.sumar.audio

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.time.TimeSource

/**
 * A sound loop under a screen ([AudioTrack.StationLoop], under the intro and behind
 * "Următoarea stație"): [track] plays over and over, with no end, for as long as [playing]
 * is true and the app is on screen. It has a player of its own from [audioPlayers], apart from any
 * recording on the same screen.
 *
 * - Starting, it fades in over [fadeInMillis] (0 = full volume straight away).
 * - When [playing] turns false, it fades out over [fadeOutMillis], then pauses where it got to.
 *   True again, it fades back in from there.
 * - When the app leaves the screen it pauses at once, and fades back in when the visitor returns
 *   if [playing] is still true. No background playback, as with the stations.
 * - Leaving the composition stops it straight away and frees its player. To end it softly, set
 *   [playing] to false and wait [fadeOutMillis] before leaving.
 */
@Composable
fun LoopingAudio(
    audioPlayers: AudioPlayerFactory,
    track: AudioTrack,
    playing: Boolean = true,
    fadeInMillis: Int = 0,
    fadeOutMillis: Int = 0,
) {
    val player = rememberAudioPlayer(audioPlayers)
    val wanted by rememberUpdatedState(playing)
    val fadeIn by rememberUpdatedState(fadeInMillis)
    val fadeOut by rememberUpdatedState(fadeOutMillis)
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateFlow.collectAsState()

    LaunchedEffect(player, track) {
        player.volume = 0f
        player.load(track, looping = true)
        // collectLatest: a change cuts the fade in progress short, and the next one carries on from
        // the volume it reached.
        snapshotFlow { wanted to lifecycleState.isAtLeast(Lifecycle.State.STARTED) }
            .collectLatest { (shouldPlay, onScreen) ->
                when {
                    shouldPlay && onScreen -> {
                        player.play()
                        player.fadeTo(1f, fadeIn)
                    }
                    onScreen -> {
                        player.fadeTo(0f, fadeOut)
                        player.pause()
                    }
                    else -> {
                        player.pause()
                        player.volume = 0f // so the way back in is a fade, not a jump
                    }
                }
            }
    }
}

/** How often a fade sets the volume: about every other frame, smooth to the ear. */
private const val FadeStepMillis = 20L

/**
 * Brings [AudioPlayer.volume] to [target] over [durationMillis], from wherever it is now.
 *
 * - The fade follows a curve that sounds even (gain = level²). In plain gain a fade out would seem
 *   to hold, then drop away at the very end.
 * - Only the part of the way still to go takes time: from half-way, half of [durationMillis].
 * - Timed by the clock, not by animation frames, so Android's "Remove animations" setting doesn't
 *   turn it into a cut.
 * - Cancelled, it leaves the volume where it got to.
 */
suspend fun AudioPlayer.fadeTo(target: Float, durationMillis: Int) {
    val from = sqrt(volume.coerceIn(0f, 1f))
    val to = sqrt(target.coerceIn(0f, 1f))
    val millis = durationMillis * abs(to - from)
    if (millis < FadeStepMillis) {
        volume = to * to
        return
    }
    val start = TimeSource.Monotonic.markNow()
    while (true) {
        val t = (start.elapsedNow().inWholeMilliseconds / millis).coerceAtMost(1f)
        val level = from + (to - from) * t
        volume = level * level
        if (t >= 1f) return
        delay(FadeStepMillis)
    }
}
