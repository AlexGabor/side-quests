package com.oanatopan.artproject.sumar.audio

import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.ExperimentalResourceApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Guards the fixed set of recordings: every [AudioTrack] must have its file in
 * `composeResources/files/audio/`. A missing or misspelled file fails here instead of as a silent
 * station in the app. Run with `./gradlew :sumar:audio:jvmTest`.
 */
class AudioTrackFilesTest {
    @OptIn(ExperimentalResourceApi::class)
    @Test
    fun everyTrackHasItsFile() = runBlocking {
        for (track in AudioTrack.entries) {
            // Throws MissingResourceException, naming the path, if the file isn't there.
            val bytes = Res.readBytes(track.resourcePath)
            assertTrue(bytes.isNotEmpty(), "${track.resourcePath} is empty")
        }
    }

    @Test
    fun noTwoTracksShareAFile() {
        val fileNames = AudioTrack.entries.map { it.fileName }
        assertEquals(fileNames.size, fileNames.toSet().size, "Duplicate file names: $fileNames")
    }
}
