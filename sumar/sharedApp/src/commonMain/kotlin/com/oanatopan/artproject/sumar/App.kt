package com.oanatopan.artproject.sumar

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.oanatopan.artproject.design.theme.SumarTheme
import com.oanatopan.artproject.sumar.audio.AudioPlayerFactory
import com.oanatopan.artproject.sumar.audio.PreviewAudioPlayer

/**
 * Each platform brings its own [progressStore] (where the visitor's place on the route is saved)
 * and [audioPlayers] (what plays the station recordings).
 */
@Composable
fun App(progressStore: ProgressStore, audioPlayers: AudioPlayerFactory) {
    SumarTheme {
        RootNavigation(progressStore, audioPlayers)
    }
}

@Preview
@Composable
private fun AppPreview() {
    App(InMemoryProgressStore(), PreviewAudioPlayer.Factory)
}
