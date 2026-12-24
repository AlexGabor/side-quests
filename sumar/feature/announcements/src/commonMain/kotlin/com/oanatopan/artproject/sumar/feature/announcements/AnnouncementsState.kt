package com.oanatopan.artproject.sumar.feature.announcements

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.oanatopan.artproject.sumar.audio.AudioPlayer

/**
 * Which announcement is open, and what a tap does to the audio.
 *
 * Every announcement plays through the one [player], so two can never be heard at once.
 * - Tapping a closed one opens it, already playing from the start (Oana, 2026-12-24). If another one
 *   was open, that one closes and its audio stops.
 * - Tapping the open one closes it and pauses its audio.
 */
@Stable
internal class AnnouncementsState(private val player: AudioPlayer) {
    /** The open announcement's [Announcement.id], or null while they're all closed. */
    var expandedId: String? by mutableStateOf(null)
        private set

    fun onItemClick(announcement: Announcement) {
        if (expandedId != null) player.pause()
        if (announcement.id == expandedId) {
            expandedId = null
            return
        }
        player.load(announcement.audio)
        player.play()
        expandedId = announcement.id
    }

    /**
     * The play/pause button inside [announcement]. Ignored unless it's the open one: one that is
     * closing stays on screen for a moment, but the player has already moved on.
     */
    fun onPlayPauseClick(announcement: Announcement) {
        if (announcement.id != expandedId) return
        if (player.state.value.isPlaying) player.pause() else player.play()
    }
}

@Composable
internal fun rememberAnnouncementsState(player: AudioPlayer): AnnouncementsState =
    remember(player) { AnnouncementsState(player) }
