package com.oanatopan.artproject.sumar.feature.announcements

import androidx.compose.runtime.Immutable
import com.oanatopan.artproject.sumar.audio.AudioTrack

/** One recorded announcement on the Anunțuri screen. */
@Immutable
data class Announcement(
    /** Stable and unique: it keys the list and says which one is open. */
    val id: String,
    /** When it was published, shown as it is, e.g. "12 decembrie 2026, 09:15". */
    val dateTime: String,
    /** A paragraph or so, shown under the player once it's open. */
    val text: String,
    val audio: AudioTrack,
)

/** Placeholder paragraphs, a long one and a short one, so open items differ in height. */
private val placeholderTexts = listOf(
    "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Integer posuere erat a ante venenatis " +
        "dapibus, posuere velit aliquet. Maecenas faucibus mollis interdum. Donec ullamcorper nulla non " +
        "metus auctor fringilla, sed posuere consectetur est at lobortis. Cras mattis consectetur purus " +
        "sit amet fermentum.",
    "Vestibulum id ligula porta felis euismod semper. Nullam quis risus eget urna mollis ornare vel eu " +
        "leo. Aenean lacinia bibendum nulla sed consectetur.",
)

/**
 * Placeholder announcements, newest first, until real ones exist. They take the stations'
 * placeholder recordings in turn (N beeps = Stație N), so switching from one to another is easy
 * to hear, and lorem ipsum for their text.
 */
internal val FakeAnnouncements: List<Announcement> = listOf(
    "12 decembrie 2026, 09:15",
    "10 decembrie 2026, 18:40",
    "8 decembrie 2026, 12:00",
    "5 decembrie 2026, 16:30",
    "1 decembrie 2026, 10:00",
    "28 noiembrie 2026, 19:45",
    "24 noiembrie 2026, 11:20",
    "20 noiembrie 2026, 14:05",
    "15 noiembrie 2026, 17:30",
    "9 noiembrie 2026, 08:50",
).mapIndexed { index, dateTime ->
    Announcement(
        id = "fake-$index",
        dateTime = dateTime,
        text = placeholderTexts[index % placeholderTexts.size],
        audio = AudioTrack.entries[index % AudioTrack.entries.size],
    )
}
