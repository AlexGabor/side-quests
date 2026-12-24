package com.oanatopan.artproject.sumar.feature.journey

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.backpack
import org.jetbrains.compose.resources.DrawableResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * The backpack the toy travels in, from station to station (`Rucsac.png`, 2026-12-19): a cut-out
 * with a transparent background, drawn free on the sky like the toys. 840 px tall, so it stays
 * sharp when it grows at the end of the journey.
 */
internal val BackpackImage: DrawableResource = Res.drawable.backpack

/** Side of the square the toy and the backpack are each fitted into, on screen, whatever the zoom. */
private val LuggageSize = 96.dp

/**
 * From the centre of the station's ring to the near top corner of each square, in map units, the
 * same along both axes: the toy's top-right corner diagonally below the ring to the left, and the
 * backpack's top-left corner mirrored to the right (Oana's sketch, 2026-12-19: "Jucărie" on the
 * left, "Rucsac" on the right).
 */
private const val LuggageOffset = 24f

/** The toy appearing, once the camera has zoomed in on a station and the name tag has popped up. */
internal const val ToyAppearMillis = 400

/** The backpack appearing once the story has ended and the camera has zoomed back out. */
internal const val BackpackAppearMillis = 400

/** The toy's way onto the backpack, once the visitor moves on. */
internal const val PackMillis = 800

/** The toy disappearing once it's right on top of the backpack. */
internal const val ToyVanishMillis = 250

/** The backpack's little bump as the toy goes in. */
internal const val BounceMillis = 300

/** The backpack's way into the train dot as a ride starts. */
internal const val BoardMillis = 1500

/** How high the toy's way onto the backpack arcs above a straight line, on screen. */
private val PackArc = 36.dp

/** How much bigger the backpack gets at the top of its bump. */
private const val BounceGrowth = 0.1f

/** The end (Stație 7): the red light coming up around the abandoned backpack before it moves. */
internal const val AlarmLightMillis = 600

/** The end: the backpack's slow way onto the station, growing as it goes (Oana, 2026-12-24: ~10 s). */
internal const val AlarmMoveMillis = 10_000

/** The end: one red pulse, over and over until the journey is left. */
internal const val AlarmBeatMillis = 1200

/**
 * How big the abandoned backpack's square grows, as a share of the screen's shorter side: the big
 * green square in Oana's sketch (`sketch2.jpg`, 2026-12-19) is ~510 px on a 920 px wide screen,
 * centred on Stație 7's ring.
 */
private const val AlarmShare = 0.56f

/** How much the abandoned backpack swells with each red pulse. */
private const val AlarmThrob = 0.04f

private val AlarmRed = Color(0xFFFF2B3B)
private val AlarmRingWidth = 3.dp

/**
 * The toy of the current station and the backpack, with where their animations are, each from 0
 * to 1:
 * - [toyIn] the toy appearing, [backpackIn] the backpack appearing;
 * - [packed] the toy's way onto the backpack, [toyOut] the toy disappearing once it's on top, and
 *   [bounce] the backpack's bump as it goes in;
 * - [aboard] the backpack's way into the train dot as a ride starts;
 * - at the end (Stație 7): [alarmLight] the red light coming up around the backpack, [alarm] its way
 *   onto the station as it grows, and [alarmBeat] where the red pulse is in its beat.
 */
internal class Luggage(
    val toy: Painter,
    val backpack: Painter,
    val toyIn: Float,
    val backpackIn: Float,
    val packed: Float,
    val toyOut: Float,
    val bounce: Float,
    val aboard: Float,
    val alarmLight: Float,
    val alarm: Float,
    val alarmBeat: Float,
)

/**
 * Draws the toy and the backpack around the station at [here], free on the sky with no frame, where
 * [camera] has put it. Their size stays the same on screen while the camera zooms; their place
 * follows the ring. What shows comes from [luggage] alone:
 *
 * - The toy, at the bottom left of the ring, as it appears ([Luggage.toyIn]).
 * - The backpack on the right, mirroring the toy across the ring ([Luggage.backpackIn]).
 * - The toy's way onto it along a small arc, then the toy disappearing on top of it, while the
 *   backpack bumps ([Luggage.packed], [Luggage.toyOut], [Luggage.bounce]).
 * - The backpack shrinking into the train dot at [train] as a ride starts ([Luggage.aboard]).
 * - At the end, the abandoned backpack pulsing in red light, moving onto the station's ring and
 *   growing to [AlarmShare] of the screen ([Luggage.alarmLight], [Luggage.alarm]).
 */
internal fun DrawScope.drawLuggage(
    luggage: Luggage,
    camera: MapCamera,
    here: Offset,
    train: Offset,
) {
    val box = LuggageSize.toPx()
    val half = box / 2
    val toyHome = camera.toScreen(here + Offset(-LuggageOffset, LuggageOffset)) + Offset(-half, half)
    val backpackHome = camera.toScreen(here + Offset(LuggageOffset, LuggageOffset)) + Offset(half, half)

    // The backpack: onto the station and growing at the end, or into the train dot on a ride.
    val onStation = lerp(backpackHome, camera.toScreen(here), luggage.alarm)
    val backpackCenter = lerp(onStation, camera.toScreen(train), luggage.aboard)
    val backpackBox = box + (AlarmShare * size.minDimension - box) * luggage.alarm
    val bump = 1f + BounceGrowth * sin(PI.toFloat() * luggage.bounce)
    // 0 → 1 → 0 once a beat, smoothly, like the station's breathing glow.
    val breath = 0.5f - 0.5f * cos(2f * PI.toFloat() * luggage.alarmBeat)
    val throb = 1f + AlarmThrob * breath * luggage.alarmLight
    val backpackScale = (0.6f + 0.4f * luggage.backpackIn) * bump * throb * (1f - luggage.aboard)

    if (luggage.alarmLight > 0f) {
        drawAlarmLight(backpackCenter, backpackBox * backpackScale / 2, luggage.alarmLight, breath, luggage.alarmBeat)
    }
    if (luggage.backpackIn > 0f) {
        drawFitted(luggage.backpack, backpackCenter, backpackBox, backpackScale, luggage.backpackIn * (1f - luggage.aboard))
    }

    // The toy, over the backpack, so it reads as going onto it rather than behind.
    if (luggage.toyIn > 0f && luggage.toyOut < 1f) {
        val way = luggage.packed
        val center = lerp(toyHome, backpackCenter, way) - Offset(0f, PackArc.toPx() * sin(PI.toFloat() * way))
        val scale = (0.6f + 0.4f * luggage.toyIn) * (1f - 0.2f * way) * (1f - 0.4f * luggage.toyOut)
        drawFitted(luggage.toy, center, box, scale, luggage.toyIn * (1f - luggage.toyOut))
    }
}

/**
 * The abandoned backpack's alarm, around [center], for a backpack [radius] px across from its
 * centre: like a station's light, but red. A glow that breathes with the beat ([breath], 0 → 1 → 0),
 * and rings pulsing out from the backpack like the station's arrival pulse, two half a beat apart
 * ([beat]). [light] (0 → 1) brings it all up.
 */
private fun DrawScope.drawAlarmLight(center: Offset, radius: Float, light: Float, breath: Float, beat: Float) {
    fun red(alpha: Float) = AlarmRed.copy(alpha = (alpha * light).coerceIn(0f, 1f))
    val reach = radius * 1.7f
    drawCircle(
        // Fades to clear red, not Color.Transparent (clear black), so it doesn't grey on Android.
        brush = Brush.radialGradient(
            0f to red(0.55f + 0.25f * breath),
            0.55f to red(0.25f + 0.2f * breath),
            1f to red(0f),
            center = center,
            radius = reach,
        ),
        radius = reach,
        center = center,
    )
    for (ring in 0..1) {
        val p = (beat + 0.5f * ring) % 1f
        drawCircle(
            color = red(1f - p),
            radius = radius * (1f + p),
            center = center,
            style = Stroke(AlarmRingWidth.toPx()),
        )
    }
}

/**
 * Draws [painter] fitted into a [box] px square centred on [center], keeping its proportions,
 * at [scale] and [alpha].
 */
private fun DrawScope.drawFitted(painter: Painter, center: Offset, box: Float, scale: Float, alpha: Float) {
    val intrinsic = painter.intrinsicSize
    // Unspecified (NaN) or empty while the image is still loading: nothing to draw yet.
    if (!(intrinsic.width > 0f && intrinsic.height > 0f) || scale <= 0f || alpha <= 0f) return
    val fit = box * scale / maxOf(intrinsic.width, intrinsic.height)
    val size = Size(intrinsic.width * fit, intrinsic.height * fit)
    translate(center.x - size.width / 2, center.y - size.height / 2) {
        with(painter) { draw(size, alpha.coerceAtMost(1f)) }
    }
}
