package com.oanatopan.artproject.sumar.feature.title

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.StatusBarIcons
import com.oanatopan.artproject.design.theme.SumarTheme
import com.oanatopan.artproject.design.theme.journey_map_background
import com.oanatopan.artproject.design.theme.resume_continue
import com.oanatopan.artproject.design.theme.resume_last_stop
import com.oanatopan.artproject.design.theme.resume_restart
import com.oanatopan.artproject.design.theme.station_title_3
import com.oanatopan.artproject.design.theme.title_announcements
import com.oanatopan.artproject.design.theme.title_credits
import com.oanatopan.artproject.design.theme.title_start
import com.oanatopan.artproject.design.theme.title_subtitle
import com.oanatopan.artproject.design.theme.title_wordmark
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * The app's title screen: wordmark, subtitle, and actions over the full-bleed constellation map
 * ("Harta Mama Noastra"), the same image the journey screens travel across.
 *
 * With no journey saved, the actions are Figma's START and CREDITS. With one saved ([resumeAt]
 * is the title of the station it stopped at), START gives way to CONTINUĂ on the same orange
 * button, with where it picks up above it, and DE LA ÎNCEPUT, which starts over just as START
 * does. No Figma frame for that state yet.
 *
 * ANUNȚURI (teal, above CREDITS, in both states) opens the announcements. Not in Figma either.
 *
 * Positions below are exact values read from the Figma dev-mode connector: the wordmark sits
 * 61dp below the (real, OS-drawn) status bar rather than being vertically centered, and the
 * buttons are pinned to the bottom of the screen with a 38dp gap between them. The landscape map
 * is scaled to the screen's height and centred, which frames Stație 3 and 4 between the wordmark
 * and the buttons.
 */
@Composable
fun TitleScreen(
    onStartClick: () -> Unit,
    onCreditsClick: () -> Unit,
    onAnnouncementsClick: () -> Unit,
    resumeAt: String? = null,
    onContinueClick: () -> Unit = {},
) {
    StatusBarIcons(dark = false)

    Box(
        modifier = Modifier.background(SumarTheme.colors.background).fillMaxSize(),
    ) {
        Image(
            painter = painterResource(Res.drawable.journey_map_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .safeDrawingPadding()
                .padding(top = 61.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(Res.string.title_wordmark),
                style = SumarTheme.typography.title,
                color = SumarTheme.colors.heading,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(Res.string.title_subtitle),
                style = SumarTheme.typography.body,
                color = SumarTheme.colors.heading,
                textAlign = TextAlign.Center,
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(38.dp),
        ) {
            if (resumeAt == null) {
                TitleButton(text = stringResource(Res.string.title_start), primary = true, onClick = onStartClick)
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
                    TitleButton(text = stringResource(Res.string.resume_continue), primary = true, onClick = onContinueClick)
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (resumeAt != null) {
                    TitleButton(text = stringResource(Res.string.resume_restart), primary = false, onClick = onStartClick)
                }
                TitleButton(text = stringResource(Res.string.title_announcements), primary = false, onClick = onAnnouncementsClick)
                TitleButton(text = stringResource(Res.string.title_credits), primary = false, onClick = onCreditsClick)
            }
        }
    }
}

/**
 * Figma's "Buton Primary" (orange, START: 27dp corners, 50/16dp padding, 32sp) or
 * "Buton Secondary" (teal, CREDITS: 22dp corners, 20/6dp padding, 20sp).
 */
@Composable
private fun TitleButton(
    text: String,
    primary: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .background(
                color = if (primary) SumarTheme.colors.primaryAction else SumarTheme.colors.secondaryAction,
                shape = RoundedCornerShape(if (primary) 27.dp else 22.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = if (primary) 50.dp else 20.dp, vertical = if (primary) 16.dp else 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = if (primary) SumarTheme.typography.buttonLarge else SumarTheme.typography.buttonSmall,
            color = SumarTheme.colors.onAction,
        )
    }
}

@Preview
@Composable
private fun TitleScreenPreview() {
    SumarTheme {
        TitleScreen(onStartClick = {}, onCreditsClick = {}, onAnnouncementsClick = {})
    }
}

@Preview
@Composable
private fun TitleScreenWithSavedJourneyPreview() {
    SumarTheme {
        TitleScreen(
            onStartClick = {},
            onCreditsClick = {},
            onAnnouncementsClick = {},
            resumeAt = stringResource(Res.string.station_title_3),
        )
    }
}
