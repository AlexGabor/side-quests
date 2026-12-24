package com.oanatopan.artproject.sumar.feature.journey

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.oanatopan.artproject.design.theme.LabelButton
import com.oanatopan.artproject.design.theme.LabelButtonSize
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.ScreenTopBar
import com.oanatopan.artproject.design.theme.SumarTheme
import com.oanatopan.artproject.design.theme.journey_map_background
import com.oanatopan.artproject.design.theme.post_audio_next
import com.oanatopan.artproject.sumar.audio.AudioPlayer
import com.oanatopan.artproject.sumar.audio.AudioPlayerFactory
import com.oanatopan.artproject.sumar.audio.AudioTrack
import com.oanatopan.artproject.sumar.audio.LoopingAudio
import com.oanatopan.artproject.sumar.audio.PlaybackState
import com.oanatopan.artproject.sumar.audio.PreviewAudioPlayer
import com.oanatopan.artproject.sumar.audio.rememberAudioPlayer
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow

/**
 * Where the journey is (Oana, 2026-12-19):
 * - [Entering]: the metro coming in from ring 0 to Stație 1 (at the start of a new journey only),
 *   with Stație 1's story already playing.
 * - [Listening]: at a station, its story playing. The camera zooms in, the name tag pops up, and
 *   then the toy appears.
 * - [Ending]: the story has ended. The camera zooms back out and the backpack appears.
 * - [Finished]: the toy and the backpack side by side, and "Următoarea stație" waits. At the
 *   last station nothing waits: the journey is over, and the app goes on to Anunțuri by itself.
 * - [Packing]: "Următoarea stație" tapped. The toy goes onto the backpack and disappears, while the
 *   button and its loop fade out.
 * - [Riding]: to the next station, with the backpack aboard and that station's story already
 *   playing.
 * - [Finale]: the last station, from 3:25 into its story. The metro leaves alone for ring 8 while
 *   the toy goes into the backpack; then the abandoned backpack pulses red and moves onto the
 *   station. The story (with the alarm) plays on, and once it has ended, [Finished].
 */
internal enum class JourneyPhase { Entering, Listening, Ending, Finished, Packing, Riding, Finale }

/** The metro is on the track: its dot and trail are on the map. */
internal val JourneyPhase.metroOnTrack
    get() = this == JourneyPhase.Entering || this == JourneyPhase.Riding || this == JourneyPhase.Finale

/** What the bottom of the screen holds. */
private enum class BottomPanel { AudioBar, Buttons, Empty }

private val JourneyPhase.bottomPanel
    get() = when (this) {
        // A story plays from the moment the metro sets off for its station until it ends.
        JourneyPhase.Entering, JourneyPhase.Riding, JourneyPhase.Listening, JourneyPhase.Finale -> BottomPanel.AudioBar
        // Still there while the toy goes onto the backpack, fading out with the loop.
        JourneyPhase.Finished, JourneyPhase.Packing -> BottomPanel.Buttons
        JourneyPhase.Ending -> BottomPanel.Empty
    }

/**
 * Height of Figma's "Audio Bar & Controls". Once a station's audio has finished, "Următoarea stație"
 * sits on the map in the same space, with no panel behind it. The camera keeps the station above
 * this space on every screen, so the station doesn't move when the Audio Bar goes away.
 */
private val BottomPanelHeight = 164.dp

/**
 * An even glide: the speed builds up over the first [speedUp] of the time, holds, and eases off over
 * the last [slowDown] (either may be 0). Over a 30 s ride, an ease-in-out would creep for seconds at
 * each end; this keeps the metro moving like a train.
 */
private class GlideEasing(private val speedUp: Float, private val slowDown: Float) : Easing {
    // The steady speed that covers the whole way: each ramp covers 2/3 of what it would over its time.
    private val cruise = 1f / (1f - (speedUp + slowDown) / 3f)

    override fun transform(fraction: Float): Float = when {
        fraction <= 0f -> 0f
        fraction >= 1f -> 1f
        fraction < speedUp -> cruise * speedUp * ramp(fraction / speedUp)
        fraction > 1f - slowDown -> 1f - cruise * slowDown * ramp((1f - fraction) / slowDown)
        else -> cruise * (fraction - speedUp / 3f)
    }

    /** The way covered over [x] of a ramp whose speed grows as 1 − (1 − x)², in ramp lengths. */
    private fun ramp(x: Float) = x - 1f / 3f + (1f - x).pow(3) / 3f
}

/** A ride between stations: 4.5 s to pull away, an even glide, 4.5 s to brake into the station. */
private val RideEasing = GlideEasing(speedUp = 0.15f, slowDown = 0.15f)

/**
 * The metro's way in from ring 0 to Stație 1, with the camera waiting at the station: a quick run-in
 * that brings it on screen after about 4 s, then an even glide (~7 map units a second) that brakes
 * over the last 4.5 s. A plain ease-out over 30 s would leave it creeping for the last 10 s.
 */
private val EntranceGlide = GlideEasing(speedUp = 0f, slowDown = 0.15f)
private val EntranceEasing = Easing { fraction ->
    0.45f * EntranceGlide.transform(fraction) + 0.55f * (1f - (1f - fraction).pow(12))
}

/** The metro's way out from Stație 7 at the end: the entrance in reverse, speeding away off screen. */
private val ExitEasing = CubicBezierEasing(0.65f, 0f, 0.8f, 0.4f)

/** The rest of a ride, when its story was skipped (⏭) on the way: the metro hurries in. */
private const val RideCatchUpMillis = 1500

/**
 * The metro follows its story (Oana, 2026-12-19) on a clock of its own, which runs while the story
 * plays and is pulled towards where the player says the story is. The player only says so 4 times
 * a second, and unevenly (its position comes from the audio hardware in uneven steps), so snapping
 * the metro to each report made it stall for a moment now and then (Oana: "it just randomly stops
 * and then starts again"). Small differences are made up gently, over about this long…
 */
private const val FollowDriftMillis = 1000f

/** …and a difference bigger than this is a jump in the story (the knob dragged, ⏮, a pause)… */
private const val FollowJumpMillis = 600f

/** …which the metro glides to in a fraction of a second: about this long. */
private const val FollowGlideMillis = 100f

/** The most the metro's clock moves in one frame, so it doesn't leap after time off screen. */
private const val FollowMaxFrameMillis = 100L

/** The camera's zoom in on a station once the metro has stopped, and back out once its story ends. */
private const val ZoomMillis = 1200

/** One breath of the glow from a listening station, in or out; a full cycle is twice this. */
private const val GlowBreathMillis = 1400

/** How faint the glow gets between breaths, as a share of its fullest. */
private const val GlowDim = 0.35f

/** The glow fading once the story has ended. */
private const val GlowFadeMillis = 600

/** A gentle sine-like ease, so the glow swells and fades without a visible turn. */
private val GlowEasing = CubicBezierEasing(0.37f, 0f, 0.63f, 1f)

/**
 * Bucla_Statie, the loop behind "Următoarea stație" (Oana, 2026-12-19): a light fade in as the
 * button shows, and once it's tapped a fade out, which the ride waits for.
 */
private const val StationLoopFadeInMillis = 2000
private const val StationLoopFadeOutMillis = 1000

/**
 * The audio screen, the post-audio screen and the ride between stations, kept as one destination
 * so the map is a single image the camera glides across, not two screens crossfading.
 *
 * Opens at [startFrom] and reports every change of place through [onProgressChange], so the
 * journey can be saved and picked up again after the app is closed. Opened in the first 30 s of a
 * story, the metro is back on the track at that point of its ride, not at the station.
 *
 * Each station's recording plays through one player made by [audioPlayers], kept for as long as
 * this screen is shown and released when the visitor leaves it.
 *
 * At every station (Oana, 2026-12-19):
 * 1. The station's story starts as the metro sets off for it, and the metro gets there 30 s into it
 *    ([RideMillis]). With [playEntrance] (a new journey, from the intro) that's Stație 1, with the
 *    metro coming in from ring 0, off screen, while the camera waits at the station. The metro
 *    moves with the story, not by the clock: it stops while the story is paused and goes back or
 *    forward when the visitor jumps in it.
 * 2. Once it has stopped, the camera zooms in and the station's name tag pops up over its ring.
 * 3. Once the tag is up, the station's toy appears at the bottom left of the ring.
 * 4. When the story ends, the camera zooms back out and a backpack appears on the right, mirroring
 *    the toy across the ring. "Următoarea stație" shows, with Bucla_Statie fading in on a loop.
 * 5. Tapped, the toy goes onto the backpack and disappears, while the loop and the button fade out
 *    (1 s). Then the metro leaves for the next station with the backpack, and step 1 again.
 *
 * At the last station, 3:25 into its story ([ExitStartMillis]), the camera zooms back out and the
 * metro leaves alone for ring 8, off screen by 3:31 (moving with the story there too), while the
 * backpack appears and the toy goes
 * into it. Then the abandoned backpack pulses in red light and moves onto the station, growing to
 * about half the screen (Oana's sketch) over 10 s. The story plays on with its alarm; as soon as it
 * has ended (or was skipped, ⏭), the journey is over and the app goes on to Anunțuri by itself
 * ([onFinish]), with no button to tap (Oana, 2026-12-24).
 */
@Composable
fun JourneyScreen(
    audioPlayers: AudioPlayerFactory,
    onBackClick: () -> Unit,
    onFinish: () -> Unit,
    startFrom: JourneyProgress = JourneyProgress(),
    playEntrance: Boolean = false,
    onProgressChange: (JourneyProgress) -> Unit = {},
) {
    // A ride is saved as the station it's heading for, at the second its story has reached. In the
    // first 30 s of that story the metro is still on its way, so the journey reopens on the track
    // (Oana, 2026-12-19: reopening at the station was wrong), from the station before or ring 0.
    val destination = startFrom.station.coerceIn(route.indices)
    val opensOnTheWay = !startFrom.audioFinished &&
        (playEntrance || startFrom.audioSeconds * 1000L < RideMillis)
    var station by rememberSaveable {
        mutableIntStateOf(if (opensOnTheWay && destination > 0) destination - 1 else destination)
    }
    var phase by rememberSaveable {
        mutableStateOf(
            when {
                startFrom.audioFinished -> JourneyPhase.Finished
                opensOnTheWay && destination == 0 -> JourneyPhase.Entering
                opensOnTheWay -> JourneyPhase.Riding
                else -> JourneyPhase.Listening
            },
        )
    }
    // The station whose story is playing: on a ride, the one the metro is heading for.
    val storyStation = if (phase == JourneyPhase.Riding) station + 1 else station
    // Seconds into that story, so a track resumes where it stopped.
    var audioSeconds by rememberSaveable { mutableIntStateOf(startFrom.audioSeconds) }
    // The story has ended (or was skipped) before the metro got to its station, or during the last
    // station's finale: on arrival, or straight away in the finale, the journey goes on.
    var storyEnded by rememberSaveable { mutableStateOf(false) }
    // The story was started by the metro setting off. Not on a journey reopened at a station, where
    // it carries on once the toy has appeared.
    var storyStarted by remember { mutableStateOf(false) }
    // The journey has ended and handed over to Anunțuri. Nothing is saved from then on: a late save
    // would bring the finished journey back as CONTINUĂ.
    var journeyOver by remember { mutableStateOf(false) }
    // Where the train is along the route, in stations (2.5 = halfway from Stație 3 to Stație 4,
    // −1 = ring 0, where the metro comes in from, 7 = ring 8, where it leaves to). Equal to
    // `station` except mid-ride, on the way in and at the end, and the map is drawn from it, so a
    // ride can't start or end on a stale frame. Opened on the way, it starts where the story is.
    val position = remember {
        val way = audioSeconds * 1000f / RideMillis
        Animatable(
            when (phase) {
                JourneyPhase.Entering -> -1f + EntranceEasing.transform(way)
                JourneyPhase.Riding -> station + RideEasing.transform(way)
                else -> station.toFloat()
            },
        )
    }
    // 0 = today's distance (on the rides, and once a station's story has ended), 1 = the close-up on
    // a station while its story plays (`CloseUpZoom`).
    val closeUp = remember { Animatable(0f) }
    val arrivalPulse = remember { Animatable(1f) }
    val stationGlow = remember { Animatable(0f) }
    // The toy and the backpack (`Luggage.kt`), each 0 → 1. Reopened once a station's story has
    // ended, the toy and the backpack are side by side; at the last station, the abandoned backpack
    // is already on the station in its red light.
    val opensAfterStory = phase == JourneyPhase.Finished || phase == JourneyPhase.Packing
    val opensAtEnd = phase == JourneyPhase.Finished && station == route.lastIndex
    val toyIn = remember { Animatable(if (opensAfterStory) 1f else 0f) }
    val backpackIn = remember { Animatable(if (opensAfterStory) 1f else 0f) }
    val packed = remember { Animatable(if (opensAtEnd) 1f else 0f) }
    val toyOut = remember { Animatable(if (opensAtEnd) 1f else 0f) }
    val backpackBounce = remember { Animatable(if (opensAtEnd) 1f else 0f) }
    val aboard = remember { Animatable(0f) }
    val alarmLight = remember { Animatable(if (opensAtEnd) 1f else 0f) }
    val alarm = remember { Animatable(if (opensAtEnd) 1f else 0f) }
    val alarmBeat = remember { Animatable(0f) }
    val map = imageResource(Res.drawable.journey_map_background)
    val toy = painterResource(route[station].toy)
    val backpack = painterResource(BackpackImage)
    val player = rememberAudioPlayer(audioPlayers)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val finish by rememberUpdatedState(onFinish)
    // "Următoarea stație" and the buttons under it, fading out with the loop once tapped.
    val buttonsAlpha = remember { Animatable(1f) }
    // Bucla_Statie, while "Următoarea stație" waits. Not at the last station, which has no button.
    LoopingAudio(
        audioPlayers = audioPlayers,
        track = AudioTrack.StationLoop,
        playing = phase == JourneyPhase.Finished && station != route.lastIndex,
        fadeInMillis = StationLoopFadeInMillis,
        fadeOutMillis = StationLoopFadeOutMillis,
    )

    // Where the metro's arrival leads: the station's story, or, if it has already ended on the way,
    // straight to its end.
    fun arrivalPhase() = when {
        !storyEnded -> JourneyPhase.Listening
        station == route.lastIndex -> JourneyPhase.Finished
        else -> JourneyPhase.Ending
    }

    // Each story starts as the metro sets off for its station (Oana, 2026-12-19): on the way in to
    // Stație 1 and on every ride. Only while the app is on screen, so a story never starts in the
    // background.
    LaunchedEffect(phase) {
        if (phase != JourneyPhase.Entering && phase != JourneyPhase.Riding) return@LaunchedEffect
        storyStarted = true
        player.playOnceLoaded(route[storyStation].audio, lifecycle)
    }
    LaunchedEffect(phase) {
        when (phase) {
            // The camera waits at Stație 1 while the metro comes in from ring 0, off screen, as far
            // along as Stație 1's story is (`followStory`). Skipped on the way, the metro hurries in.
            JourneyPhase.Entering -> {
                val arrived = player.followStory(
                    track = route[0].audio,
                    fromMillis = 0L,
                    toMillis = RideMillis.toLong(),
                    startAtMillis = audioSeconds * 1000L,
                    stopped = { storyEnded },
                ) { way -> position.snapTo(-1f + EntranceEasing.transform(way)) }
                if (!arrived) position.animateTo(0f, tween(RideCatchUpMillis, easing = FastOutSlowInEasing))
                phase = arrivalPhase()
            }
            // The ride moves with the next station's story: it gets there 30 s into it, stops while
            // it's paused, and goes back or forward when the visitor jumps in it.
            JourneyPhase.Riding -> {
                val from = station
                // The backpack goes aboard as the metro pulls away.
                launch { aboard.animateTo(1f, tween(BoardMillis, easing = FastOutSlowInEasing)) }
                val arrived = player.followStory(
                    track = route[from + 1].audio,
                    fromMillis = 0L,
                    toMillis = RideMillis.toLong(),
                    startAtMillis = audioSeconds * 1000L,
                    stopped = { storyEnded },
                ) { way -> position.snapTo(from + RideEasing.transform(way)) }
                if (!arrived) position.animateTo(from + 1f, tween(RideCatchUpMillis, easing = FastOutSlowInEasing))
                // The next station starts with neither the toy nor the backpack, before its first
                // frame, so neither can flash in at full.
                for (step in listOf(toyIn, backpackIn, packed, toyOut, backpackBounce, aboard)) step.snapTo(0f)
                // The button faded out as the ride began; it's whole again for the next station.
                buttonsAlpha.snapTo(1f)
                station++
                phase = arrivalPhase()
            }
            // The story has ended, and the camera zooms back out (below). Then the backpack appears,
            // and with it the button.
            JourneyPhase.Ending -> {
                // Had the story ended before the toy was all there, it finishes appearing.
                launch { toyIn.animateTo(1f, tween(ToyAppearMillis)) }
                snapshotFlow { closeUp.value }.first { it == 0f }
                backpackIn.animateTo(1f, tween(BackpackAppearMillis, easing = FastOutSlowInEasing))
                phase = JourneyPhase.Finished
            }
            // "Următoarea stație" tapped: Bucla_Statie fades out (LoopingAudio, above) and the button
            // with it, the name tag shrinks away, and the toy goes onto the backpack and disappears.
            // Only then does the metro leave, with the next story. The fade is timed by the clock,
            // like the audio's, so the next story never starts under the loop.
            JourneyPhase.Packing -> {
                toyIn.snapTo(1f) // already there, unless the app was restarted mid-way
                backpackIn.snapTo(1f)
                launch { buttonsAlpha.animateTo(0f, tween(StationLoopFadeOutMillis)) }
                val loopFaded = launch { delay(StationLoopFadeOutMillis.toLong()) }
                packToy(packed, toyOut, backpackBounce)
                loopFaded.join()
                audioSeconds = 0
                storyEnded = false
                phase = JourneyPhase.Riding
            }
            // The end (Oana, 2026-12-19). From 3:25 into Stație 7's story the camera stays on the
            // station, zooming back out (below), while the metro leaves alone for ring 8 until 3:31,
            // moving with the story. Meanwhile the backpack appears and the toy goes into it. Then the
            // abandoned backpack pulses in red light and moves onto the station, growing as it goes.
            // The story (with the alarm) plays on. As soon as it has ended, the journey is over,
            // however far the backpack has got (changing the phase stops these animations).
            JourneyPhase.Finale -> {
                val from = station
                launch {
                    val metroGone = launch {
                        player.followStory(
                            track = route[from].audio,
                            fromMillis = ExitStartMillis,
                            toMillis = ExitEndMillis,
                            stopped = { storyEnded },
                        ) { way -> position.snapTo(from + ExitEasing.transform(way)) }
                    }
                    launch { toyIn.animateTo(1f, tween(ToyAppearMillis)) }
                    backpackIn.animateTo(1f, tween(BackpackAppearMillis, easing = FastOutSlowInEasing))
                    packToy(packed, toyOut, backpackBounce)
                    metroGone.join()
                    alarmLight.animateTo(1f, tween(AlarmLightMillis))
                    alarm.animateTo(1f, tween(AlarmMoveMillis, easing = FastOutSlowInEasing))
                }
                snapshotFlow { storyEnded }.first { it }
                phase = JourneyPhase.Finished
            }
            // At the last station the journey is over: on to Anunțuri by itself (Oana, 2026-12-24).
            // Anywhere else, "Următoarea stație" waits for a tap.
            JourneyPhase.Finished -> {
                if (station == route.lastIndex) {
                    journeyOver = true
                    finish()
                }
            }
            JourneyPhase.Listening -> Unit
        }
    }
    // Reported on every change, so closing the app at any moment loses nothing. On the way to a
    // station, its story is already playing, so a ride is saved as that station at the story's
    // second: reopened, the metro is back where the story puts it on the track (see `opensOnTheWay`).
    // From the end of a story on, the station counts as finished: at the last station, with the
    // abandoned backpack on it.
    val reportProgress by rememberUpdatedState(onProgressChange)
    LaunchedEffect(Unit) {
        snapshotFlow {
            when (phase) {
                JourneyPhase.Riding -> JourneyProgress(station + 1, audioFinished = storyEnded, audioSeconds = audioSeconds)
                JourneyPhase.Entering, JourneyPhase.Listening, JourneyPhase.Finale ->
                    JourneyProgress(station, audioFinished = storyEnded, audioSeconds = audioSeconds)
                JourneyPhase.Ending, JourneyPhase.Finished, JourneyPhase.Packing ->
                    JourneyProgress(station, audioFinished = true, audioSeconds = audioSeconds)
            }
        }.collect { if (!journeyOver) reportProgress(it) }
    }
    val listening = phase == JourneyPhase.Listening
    // The camera zooms in on a station once the metro has stopped (or when the journey opens on it)
    // and back out to today's distance once its story has ended, ready for the ride. Leaving before
    // the zoom out ends doesn't restart it: it carries on into the ride.
    LaunchedEffect(station, listening) {
        closeUp.animateTo(if (listening) 1f else 0f, tween(ZoomMillis, easing = FastOutSlowInEasing))
    }
    // Once the camera has zoomed in and the name tag has popped up, the station's toy appears
    // (Oana, 2026-12-19). On a journey reopened at a station, its story then carries on by itself,
    // only while the app is on screen. At the last station, 3:25 into the story starts the finale.
    LaunchedEffect(station, listening) {
        if (!listening) return@LaunchedEffect
        toyIn.animateTo(
            1f,
            tween(ToyAppearMillis, delayMillis = ZoomMillis + TagPopMillis, easing = FastOutSlowInEasing),
        )
        val track = route[station].audio
        if (!storyStarted) {
            storyStarted = true
            player.playOnceLoaded(track, lifecycle)
        }
        if (station == route.lastIndex) {
            player.state.first { it.track == track && it.positionMillis >= ExitStartMillis }
            phase = JourneyPhase.Finale
        }
    }
    // On a station's screen (on arrival, or when the journey opens on one): a ring pulses out once,
    // then light fades in from the middle of the station and breathes until its story has ended.
    LaunchedEffect(station, listening) {
        if (!listening) {
            stationGlow.animateTo(0f, tween(GlowFadeMillis))
            return@LaunchedEffect
        }
        stationGlow.snapTo(0f)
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
    // The abandoned backpack's red pulse, from when its light comes up until the journey is left.
    val alarmOn by remember { derivedStateOf { alarmLight.value > 0f } }
    LaunchedEffect(alarmOn) {
        if (!alarmOn) return@LaunchedEffect
        // With Android's "Remove animations" on, a steady light instead of one that would flicker.
        if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) return@LaunchedEffect
        alarmBeat.snapTo(0f)
        alarmBeat.animateTo(1f, infiniteRepeatable(tween(AlarmBeatMillis, easing = LinearEasing), RepeatMode.Restart))
    }

    // The Audio Bar's track has ended, or the visitor tapped ⏭.
    fun onStoryEnd() {
        when (phase) {
            JourneyPhase.Listening -> {
                storyEnded = true
                phase = arrivalPhase()
            }
            // Before the metro has got to its station, the journey goes on once it's there. In the
            // finale it's over straight away.
            JourneyPhase.Entering, JourneyPhase.Riding, JourneyPhase.Finale -> storyEnded = true
            JourneyPhase.Ending, JourneyPhase.Finished, JourneyPhase.Packing -> Unit
        }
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
                        toyOut = toyOut.value,
                        bounce = backpackBounce.value,
                        aboard = aboard.value,
                        alarmLight = alarmLight.value,
                        alarm = alarm.value,
                        alarmBeat = alarmBeat.value,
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

        // The station's name tag, standing over its ring (Oana's sketch, 2026-12-19). It pops up out
        // of its pointer once the camera has zoomed in on a listening station (before the toy), or
        // straight away on a finished one. It shrinks back into it once "Următoarea stație" is
        // tapped, and at the end as the abandoned backpack's red light comes up over the station.
        StationTagOverlay(
            station = route[station],
            shown = when (phase) {
                JourneyPhase.Listening, JourneyPhase.Ending -> true
                JourneyPhase.Finished, JourneyPhase.Finale -> !alarmOn
                JourneyPhase.Entering, JourneyPhase.Riding, JourneyPhase.Packing -> false
            },
            popDelayMillis = if (phase == JourneyPhase.Listening) ZoomMillis else 0,
            bottomPanelHeight = BottomPanelHeight,
            zoom = { cameraZoom(closeUp.value) },
        )

        // Only the back chevron: the name tag is over the station, not the bar's title.
        ScreenTopBar(
            onBackClick = onBackClick,
            modifier = Modifier.align(Alignment.TopCenter),
        )

        AnimatedContent(
            targetState = phase.bottomPanel,
            modifier = Modifier.align(Alignment.BottomCenter),
            transitionSpec = {
                // The Audio Bar slides up as the metro sets off with the next story.
                if (targetState == BottomPanel.AudioBar) {
                    (slideInVertically { it } + fadeIn()) togetherWith fadeOut()
                } else {
                    fadeIn() togetherWith fadeOut()
                }
            },
        ) { panel ->
            // At least Figma's height: with large text set on the phone, the Audio Bar's times need more.
            val area = Modifier.fillMaxWidth().heightIn(min = BottomPanelHeight)
            when (panel) {
                // Stays put from the metro setting off until the story ends, arrival included, so
                // the story isn't reloaded on the way.
                BottomPanel.AudioBar -> StationAudioBar(
                    player = player,
                    track = route[storyStation].audio,
                    startAtSeconds = audioSeconds,
                    onPositionChange = { audioSeconds = it },
                    onCompleted = { onStoryEnd() },
                    modifier = area,
                )
                BottomPanel.Buttons -> {
                    Column(
                        // No panel: the button sits right on the map (Oana, 2026-12-13), in the
                        // Audio Bar's space.
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = BottomPanelHeight)
                            .graphicsLayer { alpha = buttonsAlpha.value }
                            .padding(top = 16.dp, bottom = 58.dp, start = 25.dp, end = 25.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // A label button like the title screen's: black with a white border, so it
                        // reads on the night sky with nothing behind it. It only acts while
                        // showing, not as it fades away. None at the last station, which goes on to
                        // Anunțuri by itself (Oana, 2026-12-24).
                        if (station != route.lastIndex) {
                            LabelButton(
                                text = stringResource(Res.string.post_audio_next),
                                onClick = { if (phase == JourneyPhase.Finished) phase = JourneyPhase.Packing },
                                size = LabelButtonSize.Medium,
                            )
                        }
                    }
                }
                // Same height as the Audio Bar, so the swap never resizes the container: while the
                // camera zooms out and the backpack appears, before the button.
                BottomPanel.Empty -> Spacer(area)
            }
        }
    }
}

/**
 * The toy's way onto the backpack ([packed]), then the toy disappearing right on top of it
 * ([toyOut]) while the backpack bumps ([bounce]).
 */
private suspend fun packToy(
    packed: Animatable<Float, AnimationVector1D>,
    toyOut: Animatable<Float, AnimationVector1D>,
    bounce: Animatable<Float, AnimationVector1D>,
) {
    coroutineScope {
        packed.animateTo(1f, tween(PackMillis, easing = FastOutSlowInEasing))
        launch { bounce.animateTo(1f, tween(BounceMillis)) }
        toyOut.animateTo(1f, tween(ToyVanishMillis))
    }
}

/**
 * Follows where [track] is in this player, frame by frame, from [fromMillis] to [toMillis] into it,
 * and hands [onProgress] how far along that stretch the story is, from 0 to 1, so the metro moves
 * with its story rather than by a set time (Oana, 2026-12-19).
 *
 * The metro keeps a clock of its own, in ms into the story: it runs with the frames while the player
 * says the story is playing, and stands still while it's paused (or not loaded yet). Each report
 * from the player (4 a second, unevenly) pulls the clock towards it: a small difference is made up
 * gently ([FollowDriftMillis]), so uneven reports never make the metro stall; a big one is a jump
 * in the story, which the metro glides to ([FollowGlideMillis]). [startAtMillis] is where the
 * metro already is, if known, so it doesn't jump on its first frame.
 *
 * Returns true once the story has got to [toMillis] and the metro with it, or false as soon as
 * [stopped] says so (the story was skipped or ended on the way).
 */
private suspend fun AudioPlayer.followStory(
    track: AudioTrack,
    fromMillis: Long,
    toMillis: Long,
    startAtMillis: Long? = null,
    stopped: () -> Boolean,
    onProgress: suspend (Float) -> Unit,
): Boolean {
    var report: PlaybackState? = null
    var clock = startAtMillis?.toFloat() ?: Float.NaN
    // How far the clock is still from the player's last report, and whether that's a jump.
    var catchUp = 0f
    var jump = false
    var lastFrame = -1L
    while (true) {
        val now = withFrameMillis { it }
        if (stopped()) return false
        val elapsed = if (lastFrame < 0L) 0f else (now - lastFrame).coerceAtMost(FollowMaxFrameMillis).toFloat()
        lastFrame = now
        val current = state.value
        if (current.track != track) continue // not loaded yet: the metro waits
        if (clock.isNaN()) clock = current.positionMillis.toFloat()
        if (current !== report) {
            report = current
            catchUp = current.positionMillis - clock
            jump = abs(catchUp) > FollowJumpMillis
        }
        if (current.isPlaying) clock += elapsed
        val step = catchUp * (1f - exp(-elapsed / if (jump) FollowGlideMillis else FollowDriftMillis))
        clock += step
        catchUp -= step
        val way = ((clock - fromMillis) / (toMillis - fromMillis)).coerceIn(0f, 1f)
        if (way >= 1f) {
            onProgress(1f)
            return true
        }
        onProgress(way)
    }
}

/** Plays [track] once the Audio Bar has loaded it, and once the app is on screen. */
private suspend fun AudioPlayer.playOnceLoaded(track: AudioTrack, lifecycle: Lifecycle) {
    lifecycle.awaitStarted()
    state.first { it.track == track }
    play()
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
            playEntrance = true,
        )
    }
}
