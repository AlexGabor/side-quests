package com.oanatopan.artproject.sumar.feature.journey

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.oanatopan.artproject.sumar.audio.AudioPlayer
import com.oanatopan.artproject.sumar.audio.AudioTrack
import com.oanatopan.artproject.sumar.audio.PlaybackStatus
import com.oanatopan.artproject.sumar.feature.player.AudioBar
import kotlinx.coroutines.flow.filter

/**
 * The Audio Bar for one station, playing [track] through [player].
 *
 * - Loads the track paused at [startAtSeconds] (the saved place). It waits for a play tap.
 * - Reports the current second through [onPositionChange], so the journey can be saved.
 * - Calls [onCompleted] when the track ends, or when the visitor taps ⏭.
 * - Pauses when the app leaves the screen, and carries on when the visitor comes back if it was
 *   playing. There's no background playback.
 */
@Composable
internal fun StationAudioBar(
    player: AudioPlayer,
    track: AudioTrack,
    startAtSeconds: Int,
    onPositionChange: (Int) -> Unit,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reportPosition by rememberUpdatedState(onPositionChange)
    val complete by rememberUpdatedState(onCompleted)

    LaunchedEffect(player, track) {
        player.load(track, startAtMillis = startAtSeconds * 1000L)
        // Only this track's updates: the player may still hold the previous station's state.
        player.state.filter { it.track == track }.collect {
            when (it.status) {
                PlaybackStatus.Ready -> reportPosition((it.positionMillis / 1000).toInt())
                PlaybackStatus.Ended -> complete()
                else -> Unit
            }
        }
    }

    var resumeOnReturn by remember { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        resumeOnReturn = player.state.value.isPlaying
        player.pause()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        if (resumeOnReturn) player.play()
        resumeOnReturn = false
    }

    val state by player.state.collectAsState()
    val current = state.takeIf { it.track == track }
    AudioBar(
        isPlaying = current?.isPlaying == true,
        positionSeconds = current?.let { (it.positionMillis / 1000).toInt() } ?: startAtSeconds,
        durationSeconds = current?.let { (it.durationMillis / 1000).toInt() } ?: 0,
        onPlayPauseClick = { if (player.state.value.isPlaying) player.pause() else player.play() },
        onRestartClick = { player.seekTo(0) },
        onSkipClick = {
            player.pause()
            complete()
        },
        modifier = modifier,
    )
}
