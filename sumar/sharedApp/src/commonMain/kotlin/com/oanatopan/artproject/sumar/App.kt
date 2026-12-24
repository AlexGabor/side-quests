package com.oanatopan.artproject.sumar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import com.oanatopan.artproject.design.theme.LocalNewsTickerHeight
import com.oanatopan.artproject.design.theme.NewsTicker
import com.oanatopan.artproject.design.theme.NewsTickerHeight
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.StatusBarIcons
import com.oanatopan.artproject.design.theme.SumarTheme
import com.oanatopan.artproject.design.theme.cd_helpline_open
import com.oanatopan.artproject.design.theme.helpline_ticker
import com.oanatopan.artproject.sumar.audio.AudioPlayerFactory
import com.oanatopan.artproject.sumar.audio.PreviewAudioPlayer
import org.jetbrains.compose.resources.stringResource

/** Where a tap on the help-line ticker goes, in the device's default browser. */
private const val HelplineUrl = "https://anes.gov.ro/"

/**
 * Each platform brings its own [progressStore] (where the visitor's place on the route is saved)
 * and [audioPlayers] (what plays the station recordings).
 *
 * Every screen has the night sky under the status bar, so its icons are light throughout.
 *
 * Across the top of every screen, just under the status bar, runs the help-line ticker (Oana,
 * 2026-12-19). It sits over the screens rather than inside them, so it keeps moving from one
 * screen to the next instead of starting over; the screens keep their top bar and wordmark clear
 * of it through [LocalNewsTickerHeight]. A tap opens [HelplineUrl] in the default browser.
 */
@Composable
fun App(progressStore: ProgressStore, audioPlayers: AudioPlayerFactory) {
    StatusBarIcons(dark = false)
    SumarTheme {
        val uriHandler = LocalUriHandler.current
        Box(modifier = Modifier.fillMaxSize()) {
            CompositionLocalProvider(LocalNewsTickerHeight provides NewsTickerHeight) {
                RootNavigation(progressStore, audioPlayers)
            }
            NewsTicker(
                text = stringResource(Res.string.helpline_ticker),
                onClickLabel = stringResource(Res.string.cd_helpline_open),
                // A device with no browser at all: the tap does nothing rather than crash the app.
                onClick = { runCatching { uriHandler.openUri(HelplineUrl) } },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)),
            )
        }
    }
}

@Preview
@Composable
private fun AppPreview() {
    App(InMemoryProgressStore(), PreviewAudioPlayer.Factory)
}
