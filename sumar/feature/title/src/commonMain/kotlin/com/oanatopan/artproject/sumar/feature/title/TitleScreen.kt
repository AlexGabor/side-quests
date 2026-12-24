package com.oanatopan.artproject.sumar.feature.title

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.oanatopan.artproject.design.theme.FittedText
import com.oanatopan.artproject.design.theme.FontScalePreviews
import com.oanatopan.artproject.design.theme.LabelButton
import com.oanatopan.artproject.design.theme.LabelButtonSize
import com.oanatopan.artproject.design.theme.LocalNewsTickerHeight
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.SkyBackground
import com.oanatopan.artproject.design.theme.SumarTheme
import com.oanatopan.artproject.design.theme.announcements_button
import com.oanatopan.artproject.design.theme.resume_continue
import com.oanatopan.artproject.design.theme.resume_last_stop
import com.oanatopan.artproject.design.theme.resume_restart
import com.oanatopan.artproject.design.theme.station_name_3
import com.oanatopan.artproject.design.theme.title_credits
import com.oanatopan.artproject.design.theme.title_start
import com.oanatopan.artproject.design.theme.title_wordmark
import org.jetbrains.compose.resources.stringResource

/**
 * The app's title screen: wordmark and actions over the full-bleed night sky
 * ([SkyBackground], the main-screen art), the same sky as the intro, announcements and credits.
 * The journey screens travel across their own map, with the stations.
 *
 * With no journey saved, the actions are Figma's START and CREDITS. With one saved ([resumeAt]
 * is the name of the station it stopped at), START gives way to CONTINUĂ on the same large
 * button, with where it picks up above it, and DE LA ÎNCEPUT, which starts over just as START
 * does. No Figma frame for that state yet.
 *
 * ANUNȚURI (above CREDITS, in both states) opens the announcements. Not in Figma either.
 *
 * The buttons are [LabelButton]s, styled like the journey screen's station label (black box,
 * white border, white text) instead of Figma's orange and teal pills; START / CONTINUĂ keep their
 * larger 32sp label. The wordmark takes the label's white text, without a box, instead of Figma's
 * teal (Oana, 2026-12-12). Figma's subtitle under it was removed (Oana, 2026-12-24).
 *
 * Positions below are exact values read from the Figma dev-mode connector: the wordmark sits
 * 61dp below the (real, OS-drawn) status bar rather than being vertically centered (25dp under
 * the help-line ticker, since 2026-12-19), and the
 * buttons are pinned to the bottom of the screen with a 38dp gap between them. The sky behind
 * them is [SkyBackground].
 */
@Composable
fun TitleScreen(
    onStartClick: () -> Unit,
    onCreditsClick: () -> Unit,
    onAnnouncementsClick: () -> Unit,
    resumeAt: String? = null,
    onContinueClick: () -> Unit = {},
) {
    val tickerHeight = LocalNewsTickerHeight.current
    SkyBackground {
        // The space under the status bar and the help-line ticker.
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .padding(top = tickerHeight),
        ) {
            // The wordmark at the top and the buttons at the bottom. If large text makes them too
            // tall for the screen, they scroll instead of running over each other.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // White like the station label. Figma's white drop shadow is dropped: on white text it
                // only blurs the letters.
                FittedText(
                    text = stringResource(Res.string.title_wordmark),
                    style = SumarTheme.typography.title.copy(shadow = null),
                    color = Color.White,
                    maxLines = 2,
                    // Figma's 61dp from the status bar already clears the ticker (36dp) by 25dp;
                    // lower only if the ticker ever grows, so the constellation stays clear.
                    modifier = Modifier.padding(top = maxOf(61.dp - tickerHeight, 25.dp)),
                )

                Column(
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 60.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(38.dp),
                ) {
                    if (resumeAt == null) {
                        LabelButton(text = stringResource(Res.string.title_start), onClick = onStartClick, size = LabelButtonSize.Large)
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            // Cream on the night sky, with a soft dark halo so stars behind it don't break it up.
                            Text(
                                text = stringResource(Res.string.resume_last_stop, resumeAt),
                                style = SumarTheme.typography.body.copy(shadow = Shadow(color = Color.Black, blurRadius = 8f)),
                                color = SumarTheme.colors.onAction,
                                textAlign = TextAlign.Center,
                            )
                            LabelButton(text = stringResource(Res.string.resume_continue), onClick = onContinueClick, size = LabelButtonSize.Large)
                        }
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        if (resumeAt != null) {
                            LabelButton(text = stringResource(Res.string.resume_restart), onClick = onStartClick)
                        }
                        LabelButton(text = stringResource(Res.string.announcements_button), onClick = onAnnouncementsClick)
                        LabelButton(text = stringResource(Res.string.title_credits), onClick = onCreditsClick)
                    }
                }
            }
        }
    }
}

@FontScalePreviews
@Composable
private fun TitleScreenPreview() {
    SumarTheme {
        TitleScreen(onStartClick = {}, onCreditsClick = {}, onAnnouncementsClick = {})
    }
}

@FontScalePreviews
@Composable
private fun TitleScreenWithSavedJourneyPreview() {
    SumarTheme {
        TitleScreen(
            onStartClick = {},
            onCreditsClick = {},
            onAnnouncementsClick = {},
            resumeAt = stringResource(Res.string.station_name_3),
        )
    }
}
