package com.oanatopan.artproject.sumar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import com.oanatopan.artproject.design.theme.LocalSystemBarsController
import com.oanatopan.artproject.design.theme.SystemBarsController
import com.oanatopan.artproject.sumar.audio.AudioPlayerFactory
import com.oanatopan.artproject.sumar.audio.ExoAudioPlayer
import com.oanatopan.artproject.sumar.audio.PreviewAudioPlayer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val insets = WindowCompat.getInsetsController(window, window.decorView)
        insets.isAppearanceLightStatusBars = false // light icons, for the night sky behind every screen
        val systemBars = SystemBarsController { dark -> insets.isAppearanceLightStatusBars = dark }
        val progressStore = SharedPreferencesProgressStore(applicationContext)
        val audioPlayers = AudioPlayerFactory { ExoAudioPlayer(applicationContext) }

        setContent {
            CompositionLocalProvider(LocalSystemBarsController provides systemBars) {
                App(progressStore, audioPlayers)
            }
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App(InMemoryProgressStore(), PreviewAudioPlayer.Factory)
}
