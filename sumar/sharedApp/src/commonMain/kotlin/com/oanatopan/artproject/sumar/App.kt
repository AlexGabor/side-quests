package com.oanatopan.artproject.sumar

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.oanatopan.artproject.design.theme.StatusBarIcons
import com.oanatopan.artproject.design.theme.SumarTheme
import com.oanatopan.artproject.sumar.audio.AudioPlayerFactory
import com.oanatopan.artproject.sumar.audio.PreviewAudioPlayer

/**
 * Each platform brings its own [progressStore] (where the visitor's place on the route is saved)
 * and [audioPlayers] (what plays the station recordings).
 *
 * Every screen has the night sky under the status bar, so its icons are light throughout.
 */
@Composable
fun App(progressStore: ProgressStore, audioPlayers: AudioPlayerFactory) {
    StatusBarIcons(dark = false)
    SumarTheme {
        RootNavigation(progressStore, audioPlayers)
    }
}

@Preview
@Composable
private fun AppPreview() {
    App(InMemoryProgressStore(), PreviewAudioPlayer.Factory)
}
