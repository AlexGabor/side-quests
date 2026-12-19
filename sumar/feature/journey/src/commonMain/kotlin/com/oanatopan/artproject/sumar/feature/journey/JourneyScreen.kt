package com.oanatopan.artproject.sumar.feature.journey

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.oanatopan.artproject.design.theme.LabelButton
import com.oanatopan.artproject.design.theme.LabelButtonSize
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.ScreenTopBar
import com.oanatopan.artproject.design.theme.SumarTheme
import com.oanatopan.artproject.design.theme.announcements_button
import com.oanatopan.artproject.design.theme.journey_map_background
import com.oanatopan.artproject.design.theme.post_audio_finish
import com.oanatopan.artproject.design.theme.post_audio_next
import com.oanatopan.artproject.sumar.audio.AudioPlayerFactory
import com.oanatopan.artproject.sumar.audio.PreviewAudioPlayer
import com.oanatopan.artproject.sumar.audio.rememberAudioPlayer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Where the journey is:
 * - [Entering]: the metro coming in from ring 0 to Stație 1 (at the start of a new journey only).
 * - [Listening]: a station's story. The toy appears once the camera has zoomed in, and the audio
 *   starts by itself.
 * - [Packing]: the story has ended. The camera zooms back out, the backpack appears and the toy
 *   goes into it, all by themselves.
 * - [Finished]: the toy is in the backpack, and "Următoarea stație" (or "Încheie traseul") waits.
 * - [Riding]: to the next station, with the backpack aboard.
 * - [Leaving]: the end. The metro leaves Stație 7 alone, for ring 8, and the backpack stays behind.
 *   Then the journey ends. The alarm is part of Stație 7's own recording (Oana, 2026-12-13), so it
 *   has no step of its own.
 */
internal enum class JourneyPhase { Entering, Listening, Packing, Finished, Riding, Leaving }

/**
 * The metro is on the track, so the screen isn't a station's own: no tag, no bottom panel, and the
 * train dot with its trail on the map.
 */
internal val JourneyPhase.moving
    get() = this == JourneyPhase.Entering || this == JourneyPhase.Riding || this == JourneyPhase.Leaving

/**
 * Height of Figma's "Audio Bar & Controls". Once a station's audio has finished, "Următoarea stație"
 * sits on the map in the same space, with no panel behind it. The camera keeps the station above
 * this space on every screen, so the station doesn't move when the Audio Bar goes away.
 */
private val BottomPanelHeight = 164.dp

/** Ease-in-out, like a train pulling away and braking into the next station. */
private val TrackEasing = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)

/**
 * The metro's way in to Stație 1: already moving when it comes on screen, then braking into the
 * station. With the ride's ease-in-out it would stay off screen for the first ~2s.
 */
private val EntranceEasing = CubicBezierEasing(0.2f, 0.6f, 0.35f, 1f)

/** The metro's way out from Stație 7 at the end: the entrance in reverse, speeding away off screen. */
private val ExitEasing = CubicBezierEasing(0.65f, 0f, 0.8f, 0.4f)

/** The camera's zoom in on a station as its story starts, and back out once its audio is done. */
private const val ZoomMillis = 1200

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
 * With [playEntrance] (a new journey, from the intro) it opens on Stație 1 with the metro coming
 * in from ring 0, off screen. The camera waits at the station, zoomed out, and zooms in once the
 * metro has stopped. At every station (product owner, 2026-12-13):
 * 1. The camera zooms in, the station's toy appears at the bottom right of the ring, and its story
 *    starts by itself.
 * 2. When the story ends, the camera zooms back out, a backpack appears on the left, mirroring the
 *    toy across the ring, and the toy goes into it.
 * 3. Only then "Următoarea stație" shows. Tapped, the metro leaves with the backpack.
 *
 * At the last station the button is "Încheie traseul", with ANUNȚURI ([onAnnouncementsClick]) under
 * it. Tapped, the camera stays on Stație 7 while the metro leaves alone for ring 8, off screen, and
 * the backpack stays behind. Once the metro has gone, [onFinish]. (The alarm the abandoned backpack
 * sets off is in Stație 7's recording.) Neither is in Figma.
 */
@Composable
fun JourneyScreen(
    audioPlayers: AudioPlayerFactory,
    onBackClick: () -> Unit,
    onFinish: () -> Unit,
    onAnnouncementsClick: () -> Unit,
    startFrom: JourneyProgress = JourneyProgress(),
    playEntrance: Boolean = false,
    onProgressChange: (JourneyProgress) -> Unit = {},
) {
    var station by rememberSaveable { mutableIntStateOf(startFrom.station.coerceIn(route.indices)) }
    var phase by rememberSaveable {
        mutableStateOf(
            when {
                startFrom.audioFinished -> JourneyPhase.Finished
                playEntrance && station == 0 -> JourneyPhase.Entering
                else -> JourneyPhase.Listening
            },
        )
    }
    // Seconds into the current station's audio, so a track resumes where it stopped.
    var audioSeconds by rememberSaveable { mutableIntStateOf(startFrom.audioSeconds) }
    // Where the train is along the route, in stations (2.5 = halfway from Stație 3 to Stație 4,
    // −1 = ring 0, where the metro comes in from, 7 = ring 8, where it leaves to). Equal to
    // `station` except mid-ride, on the way in and at the end, and the map is drawn from it, so a
    // ride can't start or end on a stale frame.
    val position = remember { Animatable(if (phase == JourneyPhase.Entering) -1f else station.toFloat()) }
    // 0 = today's distance (once a station's audio is done, and for the rides), 1 = the close-up
    // on a station while its story plays (`CloseUpZoom`).
    val closeUp = remember { Animatable(0f) }
    val arrivalPulse = remember { Animatable(1f) }
    val stationGlow = remember { Animatable(0f) }
    // The toy and the backpack (`Luggage.kt`), each 0 → 1. From the end of a station's story on,
    // the toy is in the backpack, so a journey reopened there shows it packed.
    val packedAlready = phase != JourneyPhase.Entering && phase != JourneyPhase.Listening &&
        phase != JourneyPhase.Packing
    val toyIn = remember { Animatable(if (packedAlready || phase == JourneyPhase.Packing) 1f else 0f) }
    val backpackIn = remember { Animatable(if (packedAlready) 1f else 0f) }
    val packed = remember { Animatable(if (packedAlready) 1f else 0f) }
    val backpackBounce = remember { Animatable(if (packedAlready) 1f else 0f) }
    val map = imageResource(Res.drawable.journey_map_background)
    // None of the images exist yet (2026-12-13): both null, so nothing is drawn, but every step
    // keeps its timing.
    val toy = route[station].toy?.let { painterResource(it) }
    val backpack = BackpackImage?.let { painterResource(it) }
    val player = rememberAudioPlayer(audioPlayers)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val finish by rememberUpdatedState(onFinish)

    LaunchedEffect(phase) {
        when (phase) {
            JourneyPhase.Riding -> {
                position.snapTo(station.toFloat()) // already there; only guards against drift
                position.animateTo(station + 1f, tween(rideDurationMillis(station), easing = TrackEasing))
                // The backpack is aboard. The next station starts with neither the toy nor the
                // backpack, before its first frame, so neither can flash in at full.
                toyIn.snapTo(0f)
                backpackIn.snapTo(0f)
                packed.snapTo(0f)
                backpackBounce.snapTo(0f)
                station++
                audioSeconds = 0
                phase = JourneyPhase.Listening
            }
            // The camera waits at Stație 1 while the metro comes in from ring 0, off screen.
            JourneyPhase.Entering -> {
                position.snapTo(-1f)
                position.animateTo(0f, tween(entranceDurationMillis(), easing = EntranceEasing))
                phase = JourneyPhase.Listening
            }
            // The story has ended, and the camera zooms back out (below). Then the backpack appears,
            // the toy goes into it and the backpack bumps. Only then the button.
            JourneyPhase.Packing -> {
                // Had the story been skipped before the toy was all there, it finishes appearing.
                launch { toyIn.animateTo(1f, tween(ToyAppearMillis)) }
                if (BackpackImage == null) {
                    // No backpack image yet (Oana, 2026-12-13): the button shows as soon as the
                    // camera has zoomed back out, rather than after 1.5s of steps with nothing to
                    // see. The luggage jumps to packed, as on a journey reopened here. With the
                    // image in, the steps below come back by themselves.
                    snapshotFlow { closeUp.value }.first { it == 0f }
                    backpackIn.snapTo(1f)
                    packed.snapTo(1f)
                    backpackBounce.snapTo(1f)
                } else {
                    backpackIn.animateTo(
                        1f,
                        tween(BackpackAppearMillis, delayMillis = ZoomMillis, easing = FastOutSlowInEasing),
                    )
                    packed.animateTo(1f, tween(PackMillis, easing = FastOutSlowInEasing))
                    backpackBounce.animateTo(1f, tween(BounceMillis))
                }
                phase = JourneyPhase.Finished
            }
            // The end: the camera stays on Stație 7 while the metro leaves alone for ring 8, off
            // screen, leaving the backpack behind. It's off screen for the last ~0.8s, so the
            // abandoned backpack is the last thing seen before the journey ends.
            JourneyPhase.Leaving -> {
                position.snapTo(station.toFloat())
                position.animateTo(station + 1f, tween(exitDurationMillis(), easing = ExitEasing))
                finish()
            }
            JourneyPhase.Listening, JourneyPhase.Finished -> Unit
        }
    }
    // Reported on every change, so closing the app at any moment loses nothing. A ride counts as
    // already arrived: closed mid-ride, the app reopens at the next station. So does the metro's
    // way in: closed then, the app reopens on Stație 1, without the entrance. From the end of a
    // story on, the toy counts as packed, and the metro's way out counts as Stație 7 with its
    // button showing.
    val reportProgress by rememberUpdatedState(onProgressChange)
    LaunchedEffect(Unit) {
        snapshotFlow {
            when (phase) {
                JourneyPhase.Riding -> JourneyProgress(station = station + 1)
                JourneyPhase.Entering, JourneyPhase.Listening ->
                    JourneyProgress(station, audioFinished = false, audioSeconds = audioSeconds)
                JourneyPhase.Packing, JourneyPhase.Finished, JourneyPhase.Leaving ->
                    JourneyProgress(station, audioFinished = true, audioSeconds = audioSeconds)
            }
        }.collect { reportProgress(it) }
    }
    val listening = phase == JourneyPhase.Listening
    // The camera zooms in on a station as its story starts (on arrival, or when the journey opens on
    // it) and back out to today's distance once its audio has finished, ready for the ride. Leaving
    // before the zoom out ends doesn't restart it: it carries on into the ride.
    LaunchedEffect(station, listening) {
        closeUp.animateTo(if (listening) 1f else 0f, tween(ZoomMillis, easing = FastOutSlowInEasing))
    }
    // Once the camera has zoomed in, the station's toy appears, and then its story starts by itself
    // (product owner, 2026-12-13): on arrival, or when the journey opens on a listening station.
    // Only while the app is on screen, so a story never starts in the background.
    LaunchedEffect(station, listening) {
        if (!listening) return@LaunchedEffect
        toyIn.animateTo(1f, tween(ToyAppearMillis, delayMillis = ZoomMillis, easing = FastOutSlowInEasing))
        lifecycle.awaitStarted()
        val track = route[station].audio
        player.state.first { it.track == track } // loaded by the Audio Bar
        player.play()
    }
    // On a station's screen (on arrival, or when the journey opens on one): a ring pulses out once,
    // then light fades in from the middle of the station and breathes until its audio has finished.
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

    Box(modifier = Modifier.fillMaxSize().background(SumarTheme.colors.sky)) {
        Spacer(
            modifier = Modifier.fillMaxSize().drawBehind {
                drawJourneyMap(
                    map = map,
                    station = station,
                    position = position.value,
                    phase = phase,
                    closeUp = closeUp.value,
                    arrivalPulse = arrivalPulse.value,
                    stationGlow = stationGlow.value,
                    luggage = Luggage(
                        toy = toy,
                        backpack = backpack,
                        toyIn = toyIn.value,
                        backpackIn = backpackIn.value,
                        packed = packed.value,
                        bounce = backpackBounce.value,
                    ),
                    bottomPanelHeight = BottomPanelHeight.toPx(),
                )
            },
        )

        // Hidden for now (Oana, 2026-12-13), with the placeholder rabbit: the photo box. The toy
        // has no frame any more ("fără chenar la jucărie") and is drawn with the map instead, so it
        // follows the camera with its animations (`Luggage.kt`).
        // StationPhotoOverlay(
        //     station = station,
        //     visible = phase == JourneyPhase.Finished,
        //     bottomPanelHeight = BottomPanelHeight,
        //     zoom = { cameraZoom(closeUp.value) },
        // )

        // The station's name tag, in place of a title. It fades out while the metro moves and back
        // in on arrival; its pointer hangs below the bar, towards the station.
        ScreenTopBar(
            onBackClick = onBackClick,
            modifier = Modifier.align(Alignment.TopCenter),
            titleVisible = !phase.moving,
        ) {
            StationTag(route[station])
        }

        AnimatedContent(
            targetState = phase,
            modifier = Modifier.align(Alignment.BottomCenter),
            transitionSpec = {
                if (initialState.moving || targetState.moving) {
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
                    onCompleted = { phase = JourneyPhase.Packing },
                    modifier = panel,
                )
                JourneyPhase.Finished -> {
                    val isLast = station == route.lastIndex
                    Column(
                        // No panel: the button sits right on the map (Oana, 2026-12-13). The space
                        // keeps the Audio Bar's height, except at the last station, where it grows
                        // to fit ANUNȚURI under the button (and shrinks back as they slide away
                        // for the metro's way out).
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = BottomPanelHeight)
                            .padding(top = 16.dp, bottom = 58.dp, start = 25.dp, end = 25.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Label buttons like the title screen's: black with a white border, so they
                        // read on the night sky with nothing behind them. They only act while
                        // showing, not as they slide away.
                        LabelButton(
                            text = stringResource(if (isLast) Res.string.post_audio_finish else Res.string.post_audio_next),
                            onClick = {
                                if (phase == JourneyPhase.Finished) {
                                    phase = if (isLast) JourneyPhase.Leaving else JourneyPhase.Riding
                                }
                            },
                            size = LabelButtonSize.Medium,
                        )
                        if (isLast) {
                            LabelButton(
                                text = stringResource(Res.string.announcements_button),
                                onClick = { if (phase == JourneyPhase.Finished) onAnnouncementsClick() },
                            )
                        }
                    }
                }
                // Same height as the panels, so the slide in/out never resizes the container. Empty
                // while the toy goes into the backpack, too: the button waits for it.
                JourneyPhase.Packing, JourneyPhase.Entering, JourneyPhase.Riding, JourneyPhase.Leaving ->
                    Spacer(panel)
            }
        }
    }
}

/** Suspends until the app is on screen (started), or returns straight away if it already is. */
private suspend fun Lifecycle.awaitStarted() {
    currentStateFlow.first { it.isAtLeast(Lifecycle.State.STARTED) }
}

@Preview
@Composable
private fun JourneyScreenPreview() {
    SumarTheme {
        JourneyScreen(
            audioPlayers = PreviewAudioPlayer.Factory,
            onBackClick = {},
            onFinish = {},
            onAnnouncementsClick = {},
            playEntrance = true,
        )
    }
}
