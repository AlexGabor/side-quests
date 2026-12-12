package com.oanatopan.artproject.sumar.feature.journey

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.MotionDurationScale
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

/** One breath of the glow from a listening station, in or out; a full cycle is twice this. */
private const val GlowBreathMillis = 1400

/** How faint the glow gets between breaths, as a share of its fullest. */
private const val GlowDim = 0.35f

/** A gentle sine-like ease, so the glow swells and fades without a visible turn. */
private val GlowEasing = CubicBezierEasing(0.37f, 0f, 0.63f, 1f)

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
 * At the last station, once its audio has finished, ANUNȚURI ([onAnnouncementsClick]) sits under
 * "Încheie traseul". Not in Figma.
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
    val stationGlow = remember { Animatable(0f) }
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
    // On a station's screen (on arrival, or when the journey opens on one): a ring pulses out once,
    // then light fades in from the middle of the station and breathes until its audio has finished.
    val listening = phase == JourneyPhase.Listening
    LaunchedEffect(station, listening) {
        stationGlow.snapTo(0f)
        if (!listening) return@LaunchedEffect
        arrivalPulse.snapTo(0f)
        arrivalPulse.animateTo(1f, tween(600))
        // With Android's "Remove animations" on, a steady glow instead of one that would flicker.
        if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) {
            stationGlow.snapTo(1f)
            return@LaunchedEffect
        }
        stationGlow.animateTo(1f, tween(GlowBreathMillis, easing = GlowEasing))
        stationGlow.animateTo(
            GlowDim,
            infiniteRepeatable(tween(GlowBreathMillis, easing = GlowEasing), RepeatMode.Reverse),
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Spacer(
            modifier = Modifier.fillMaxSize().drawBehind {
                drawJourneyMap(
                    map = map,
                    station = station,
                    position = position.value,
                    phase = phase,
                    arrivalPulse = arrivalPulse.value,
                    stationGlow = stationGlow.value,
                    bottomPanelHeight = BottomPanelHeight.toPx(),
                )
            },
        )

        // Only on a station's own screen, so it fades out as the ride starts and back in on arrival.
        StationPhotoOverlay(
            station = station,
            visible = phase != JourneyPhase.Riding,
            bottomPanelHeight = BottomPanelHeight,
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
                    Column(
                        // The Audio Bar's height, except at the last station, where the panel grows
                        // to fit ANUNȚURI under the button. No ride follows the last station, so
                        // the slide to and from Riding still never changes size.
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = BottomPanelHeight)
                            .background(SumarTheme.colors.playerBarBackground)
                            .padding(top = 16.dp, bottom = 58.dp, start = 25.dp, end = 25.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        PrimaryButton(
                            text = stringResource(if (isLast) Res.string.post_audio_finish else Res.string.post_audio_next),
                            onClick = { if (isLast) onFinish() else phase = JourneyPhase.Riding },
                        )
                        if (isLast) {
                            SecondaryButton(
                                text = stringResource(Res.string.announcements_button),
                                onClick = onAnnouncementsClick,
                            )
                        }
                    }
                }
                // Same height as the panels, so the slide in/out never resizes the container.
                JourneyPhase.Riding -> Spacer(panel)
            }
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
