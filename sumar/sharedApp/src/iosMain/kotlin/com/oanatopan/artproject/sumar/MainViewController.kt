package com.oanatopan.artproject.sumar

import androidx.compose.ui.window.ComposeUIViewController
import com.oanatopan.artproject.sumar.audio.AudioPlayerFactory
import com.oanatopan.artproject.sumar.audio.IosAudioPlayer
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    val progressStore = UserDefaultsProgressStore()
    val audioPlayers = AudioPlayerFactory { IosAudioPlayer() }
    return ComposeUIViewController { App(progressStore, audioPlayers) }
}
