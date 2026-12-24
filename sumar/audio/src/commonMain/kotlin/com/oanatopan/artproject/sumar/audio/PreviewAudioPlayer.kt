package com.oanatopan.artproject.sumar.audio

import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * A silent [AudioPlayer] for previews: every track is [durationMillis] long and "plays" on a clock,
 * so the interactive preview behaves like the app without decoding any audio. A looping track goes
 * round the clock again instead of ending.
 */
class PreviewAudioPlayer(private val durationMillis: Long = 225_000) : AudioPlayer {
    private val scope = MainScope()
    private var clock: Job? = null
    private var looping = false
    private val mutableState = MutableStateFlow(PlaybackState())
    override val state: StateFlow<PlaybackState> = mutableState.asStateFlow()

    override var volume: Float = 1f
        set(value) {
            field = value.coerceIn(0f, 1f)
        }

    override fun load(track: AudioTrack, startAtMillis: Long, looping: Boolean) {
        clock?.cancel()
        this.looping = looping
        mutableState.value = PlaybackState(
            track = track,
            status = PlaybackStatus.Ready,
            positionMillis = startAtMillis.coerceIn(0, durationMillis),
            durationMillis = durationMillis,
        )
    }

    override fun play() {
        val current = mutableState.value
        if (current.track == null || current.isPlaying) return
        mutableState.value = current.copy(
            status = PlaybackStatus.Ready,
            isPlaying = true,
            positionMillis = if (current.status == PlaybackStatus.Ended) 0 else current.positionMillis,
        )
        clock = scope.launch {
            while (true) {
                delay(PositionTickMillis)
                val next = mutableState.value.positionMillis + PositionTickMillis
                if (next >= durationMillis && looping) {
                    mutableState.value = mutableState.value.copy(positionMillis = next - durationMillis)
                    continue
                }
                if (next >= durationMillis) {
                    mutableState.value = mutableState.value.copy(
                        status = PlaybackStatus.Ended,
                        isPlaying = false,
                        positionMillis = durationMillis,
                    )
                    break
                }
                mutableState.value = mutableState.value.copy(positionMillis = next)
            }
        }
    }

    override fun pause() {
        clock?.cancel()
        mutableState.value = mutableState.value.copy(isPlaying = false)
    }

    override fun seekTo(millis: Long) {
        val current = mutableState.value
        mutableState.value = current.copy(
            status = if (current.status == PlaybackStatus.Ended) PlaybackStatus.Ready else current.status,
            positionMillis = millis.coerceIn(0, durationMillis),
        )
    }

    override fun release() {
        scope.cancel()
    }

    companion object {
        val Factory = AudioPlayerFactory { PreviewAudioPlayer() }
    }
}
