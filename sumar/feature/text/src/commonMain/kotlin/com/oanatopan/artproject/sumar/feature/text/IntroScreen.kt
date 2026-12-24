package com.oanatopan.artproject.sumar.feature.text

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.oanatopan.artproject.design.theme.FontScalePreviews
import com.oanatopan.artproject.design.theme.LabelButton
import com.oanatopan.artproject.design.theme.LabelButtonSize
import com.oanatopan.artproject.design.theme.ReadingBoxPadding
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.ScreenTopBar
import com.oanatopan.artproject.design.theme.SkyBackground
import com.oanatopan.artproject.design.theme.SumarTheme
import com.oanatopan.artproject.design.theme.intro_body_1
import com.oanatopan.artproject.design.theme.intro_body_2
import com.oanatopan.artproject.design.theme.intro_body_3
import com.oanatopan.artproject.design.theme.intro_continue
import com.oanatopan.artproject.design.theme.intro_title
import com.oanatopan.artproject.design.theme.readingBox
import com.oanatopan.artproject.sumar.audio.AudioPlayerFactory
import com.oanatopan.artproject.sumar.audio.AudioTrack
import com.oanatopan.artproject.sumar.audio.LoopingAudio
import com.oanatopan.artproject.sumar.audio.PreviewAudioPlayer
import org.jetbrains.compose.resources.stringResource

private val paragraphs = listOf(Res.string.intro_body_1, Res.string.intro_body_2, Res.string.intro_body_3)

/**
 * The text page between START and Stație 1, on the same night sky as the title screen: the
 * journey's top bar with the heading in a station label, the paragraphs in a white box under it,
 * and "Începe traseul" at the bottom, on the sky like START.
 *
 * The white box is as tall as its text. If the text ever outgrows the space above the button, the
 * box stops there and its text scrolls inside it.
 *
 * Bucla_Statie ([AudioTrack.StationLoop]) plays on a loop for as long as the screen is shown, through
 * a player from [audioPlayers]. It pauses while the app is off screen, and stops when the visitor
 * leaves (back, or "Începe traseul").
 */
@Composable
fun IntroScreen(
    audioPlayers: AudioPlayerFactory,
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit,
) {
    LoopingAudio(audioPlayers, AudioTrack.StationLoop)

    SkyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        ) {
            ScreenTopBar(title = stringResource(Res.string.intro_title), onBackClick = onBackClick)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(start = ReadingBoxPadding, end = ReadingBoxPadding, top = 16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .readingBox()
                        .verticalScroll(rememberScrollState())
                        .padding(ReadingBoxPadding),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    paragraphs.forEach {
                        Text(
                            text = stringResource(it),
                            style = SumarTheme.typography.reading,
                            color = SumarTheme.colors.content,
                        )
                    }
                }
            }
            // 58dp from the bottom, like the journey's bottom panels (already safe-area-aware).
            LabelButton(
                text = stringResource(Res.string.intro_continue),
                onClick = onContinueClick,
                size = LabelButtonSize.Medium,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(start = ReadingBoxPadding, end = ReadingBoxPadding, top = 24.dp, bottom = 58.dp),
            )
        }
    }
}

@FontScalePreviews
@Composable
private fun IntroScreenPreview() {
    SumarTheme {
        IntroScreen(audioPlayers = PreviewAudioPlayer.Factory, onBackClick = {}, onContinueClick = {})
    }
}
