package com.oanatopan.artproject.sumar.feature.announcements

import com.oanatopan.artproject.sumar.audio.AudioPlayer
import com.oanatopan.artproject.sumar.audio.AudioTrack
import com.oanatopan.artproject.sumar.audio.PlaybackState
import com.oanatopan.artproject.sumar.audio.PlaybackStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The tap rules of [AnnouncementsState]: one open at a time, one audio at a time.
 * Run with `./gradlew :sumar:feature:announcements:jvmTest`.
 */
class AnnouncementsStateTest {
    private val player = RecordingAudioPlayer()
    private val state = AnnouncementsState(player)
    private val first = Announcement(id = "a", dateTime = "1 decembrie 2026, 10:00", text = "Primul.", audio = AudioTrack.Station1)
    private val second = Announcement(id = "b", dateTime = "2 decembrie 2026, 10:00", text = "Al doilea.", audio = AudioTrack.Station2)

    @Test
    fun openingOneWaitsForPlay() {
        state.onItemClick(first)

        assertEquals("a", state.expandedId)
        assertEquals(listOf("load Station1"), player.calls)
        assertFalse(player.state.value.isPlaying)
    }

    @Test
    fun playPauseToggles() {
        state.onItemClick(first)

        state.onPlayPauseClick(first)
        assertTrue(player.state.value.isPlaying)

        state.onPlayPauseClick(first)
        assertFalse(player.state.value.isPlaying)
    }

    @Test
    fun openingAnotherPausesTheFirstAndPlaysTheNewOne() {
        state.onItemClick(first)
        state.onPlayPauseClick(first)
        player.calls.clear()

        state.onItemClick(second)

        assertEquals("b", state.expandedId)
        assertEquals(listOf("pause", "load Station2", "play"), player.calls)
        assertEquals(AudioTrack.Station2, player.state.value.track)
        assertTrue(player.state.value.isPlaying)
    }

    @Test
    fun tappingTheOpenOneClosesItAndPauses() {
        state.onItemClick(first)
        state.onPlayPauseClick(first)

        state.onItemClick(first)

        assertNull(state.expandedId)
        assertFalse(player.state.value.isPlaying)
    }

    @Test
    fun playPauseOnAClosedOneDoesNothing() {
        state.onItemClick(first)
        state.onItemClick(second)
        player.calls.clear()

        state.onPlayPauseClick(first) // still fading out on screen

        assertTrue(player.calls.isEmpty())
    }
}

/** Remembers what it was asked to do, and plays nothing. */
private class RecordingAudioPlayer : AudioPlayer {
    val calls = mutableListOf<String>()
    private val mutableState = MutableStateFlow(PlaybackState())
    override val state: StateFlow<PlaybackState> = mutableState

    override fun load(track: AudioTrack, startAtMillis: Long) {
        calls += "load $track"
        mutableState.value = PlaybackState(track = track, status = PlaybackStatus.Ready)
    }

    override fun play() {
        calls += "play"
        mutableState.value = mutableState.value.copy(isPlaying = true)
    }

    override fun pause() {
        calls += "pause"
        mutableState.value = mutableState.value.copy(isPlaying = false)
    }

    override fun seekTo(millis: Long) {
        calls += "seekTo $millis"
    }

    override fun release() = Unit
}
