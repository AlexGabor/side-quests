package com.oanatopan.artproject.sumar.feature.journey

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.oanatopan.artproject.design.theme.BackButton
import com.oanatopan.artproject.design.theme.PrimaryButton
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.SecondaryButton
import com.oanatopan.artproject.design.theme.StatusBarIcons
import com.oanatopan.artproject.design.theme.SumarTheme
import com.oanatopan.artproject.design.theme.announcements_button
import com.oanatopan.artproject.design.theme.journey_map_background
import com.oanatopan.artproject.design.theme.post_audio_finish
import com.oanatopan.artproject.design.theme.post_audio_next
import com.oanatopan.artproject.sumar.audio.AudioPlayerFactory
import com.oanatopan.artproject.sumar.audio.PreviewAudioPlayer
import com.oanatopan.artproject.sumar.audio.rememberAudioPlayer
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.stringResource

/** Listening to a station's audio, done and waiting for "next", or riding to the next station. */
internal enum class JourneyPhase { Listening, Finished, Riding }

/** Height of Figma's "Audio Bar & Controls"; the post-audio panel uses the same. */
private val BottomPanelHeight = 164.dp

/** Ease-in-out, like a train pulling away and braking into the next station. */
private val TrackEasing = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)

/**
 * The audio screen, the post-audio screen and the ride between stations, kept as one destination
 * so the map is a single image the camera glides across, not two screens crossfading.
 *
 * Opens at [startFrom] and reports every change of place through [onProgressChange], so the
 * journey can be saved and picked up again after the app is closed.
 *
 * Each station's recording plays through one player made by [audioPlayers], kept for as long as
 * this screen is shown and released when the visitor leaves it.
 *
 * At the last station an ANUNȚURI button floats above the bottom panel ([onAnnouncementsClick]).
 * Not in Figma.
 */
@Composable
fun JourneyScreen(
    audioPlayers: AudioPlayerFactory,
    onBackClick: () -> Unit,
    onFinish: () -> Unit,
    onAnnouncementsClick: () -> Unit,
    startFrom: JourneyProgress = JourneyProgress(),
    onProgressChange: (JourneyProgress) -> Unit = {},
) {
    var station by rememberSaveable { mutableIntStateOf(startFrom.station.coerceIn(route.indices)) }
    var phase by rememberSaveable {
        mutableStateOf(if (startFrom.audioFinished) JourneyPhase.Finished else JourneyPhase.Listening)
    }
    // Seconds into the current station's audio, so a track resumes where it stopped.
    var audioSeconds by rememberSaveable { mutableIntStateOf(startFrom.audioSeconds) }
    // Where the train is along the route, in stations (2.5 = halfway from Stație 3 to Stație 4).
    // Equal to `station` except mid-ride, and the map is drawn from it, so a ride can't start or
    // end on a stale frame.
    val position = remember { Animatable(station.toFloat()) }
    val arrivalPulse = remember { Animatable(1f) }
    val map = imageResource(Res.drawable.journey_map_background)
    val player = rememberAudioPlayer(audioPlayers)

    StatusBarIcons(dark = false)

    LaunchedEffect(phase) {
        if (phase == JourneyPhase.Riding) {
            position.snapTo(station.toFloat()) // already there; only guards against drift
            position.animateTo(station + 1f, tween(rideDurationMillis(station), easing = TrackEasing))
            station++
            audioSeconds = 0
            phase = JourneyPhase.Listening
        }
    }
    // Reported on every change, so closing the app at any moment loses nothing. A ride counts as
    // already arrived: closed mid-ride, the app reopens at the next station.
    val reportProgress by rememberUpdatedState(onProgressChange)
    LaunchedEffect(Unit) {
        snapshotFlow {
            if (phase == JourneyPhase.Riding) {
                JourneyProgress(station = station + 1)
            } else {
                JourneyProgress(station, audioFinished = phase == JourneyPhase.Finished, audioSeconds = audioSeconds)
            }
        }.collect { reportProgress(it) }
    }
    LaunchedEffect(station) {
        arrivalPulse.snapTo(0f)
        arrivalPulse.animateTo(1f, tween(600))
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Spacer(
            modifier = Modifier.fillMaxSize().drawBehind {
                drawJourneyMap(map, station, position.value, phase, arrivalPulse.value, BottomPanelHeight.toPx())
            },
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .height(56.dp),
        ) {
            BackButton(
                onClick = onBackClick,
                modifier = Modifier.align(Alignment.CenterStart),
                tint = SumarTheme.colors.onAction,
            )
            AnimatedVisibility(
                visible = phase != JourneyPhase.Riding,
                modifier = Modifier.align(Alignment.Center),
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                // Styled like the label boxes baked into the map.
                Text(
                    text = stringResource(route[station].title),
                    style = SumarTheme.typography.buttonSmall,
                    color = Color.White,
                    modifier = Modifier
                        .background(Color.Black)
                        .border(3.dp, Color.White)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }
        }

        AnimatedContent(
            targetState = phase,
            modifier = Modifier.align(Alignment.BottomCenter),
            transitionSpec = {
                if (initialState == JourneyPhase.Riding || targetState == JourneyPhase.Riding) {
                    slideInVertically { it } togetherWith slideOutVertically { it }
                } else {
                    fadeIn() togetherWith fadeOut()
                }
            },
        ) { current ->
            val panel = Modifier.fillMaxWidth().height(BottomPanelHeight)
            when (current) {
                JourneyPhase.Listening -> StationAudioBar(
                    player = player,
                    track = route[station].audio,
                    startAtSeconds = audioSeconds,
                    onPositionChange = { audioSeconds = it },
                    onCompleted = { phase = JourneyPhase.Finished },
                    modifier = panel,
                )
                JourneyPhase.Finished -> {
                    val isLast = station == route.lastIndex
                    Box(
                        modifier = panel
                            .background(SumarTheme.colors.playerBarBackground)
                            .padding(top = 16.dp, bottom = 58.dp, start = 25.dp, end = 25.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        PrimaryButton(
                            text = stringResource(if (isLast) Res.string.post_audio_finish else Res.string.post_audio_next),
                            onClick = { if (isLast) onFinish() else phase = JourneyPhase.Riding },
                        )
                    }
                }
                // Same height as the panels, so the slide in/out never resizes the container.
                JourneyPhase.Riding -> Spacer(panel)
            }
        }

        // On the map just above the panel, well below the station (which sits about halfway up).
        AnimatedVisibility(
            visible = station == route.lastIndex,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = BottomPanelHeight + 16.dp),
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            SecondaryButton(
                text = stringResource(Res.string.announcements_button),
                onClick = {
                    // Silence the station now rather than after the screen has slid away. Coming
                    // back, it waits at the same second.
                    player.pause()
                    onAnnouncementsClick()
                },
            )
        }
    }
}

@Preview
@Composable
private fun JourneyScreenPreview() {
    SumarTheme {
        JourneyScreen(audioPlayers = PreviewAudioPlayer.Factory, onBackClick = {}, onFinish = {}, onAnnouncementsClick = {})
    }
}
