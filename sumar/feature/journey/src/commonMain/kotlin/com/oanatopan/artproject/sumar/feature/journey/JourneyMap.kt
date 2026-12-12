package com.oanatopan.artproject.sumar.feature.journey

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.sin

/** Outer radius of a station ring in the art, in map units. */
private const val RingRadius = 22f

/** Radius of the dark centre of a station ring in the art, in map units (measured on all seven). */
private const val HoleRadius = 9.2f

/** How far the glow from a listening station reaches at its faintest and its fullest, in map units. */
private const val GlowReachMin = 26f
private const val GlowReachMax = 46f

/**
 * Draws the map with the camera on a "train" dot at [position] along the route, counted in
 * stations: 0 is Stație 1, 2.5 is halfway from Stație 3 to Stație 4. Mid-hop the view zooms out a
 * little. Plus the overlays for [phase]: the trail from [station] to the train, the glow on a
 * finished station, the pulse on arrival and, after it, the light that breathes out from the middle
 * of the station while its audio is on ([stationGlow], 0 = none, 1 = fullest).
 *
 * The camera depends on [position] alone, which is always exactly where the ride is. So no frame
 * can show a value left over from an earlier ride, however a device orders frames and coroutines.
 *
 * The camera keeps the current point at the focal point (centred, 55% down the area above the
 * bottom panel, so the label baked in above each ring stays visible), clamped so the image always
 * covers the screen. Called from the draw phase, so animation frames only redraw.
 */
internal fun DrawScope.drawJourneyMap(
    map: ImageBitmap,
    station: Int,
    position: Float,
    phase: JourneyPhase,
    arrivalPulse: Float,
    stationGlow: Float,
    bottomPanelHeight: Float,
) {
    val from = route[station].position
    // The last station passed, and how far along the hop after it the train is (0 when parked).
    val passed = position.toInt().coerceIn(0, route.lastIndex)
    val hop = (position - passed).coerceIn(0f, 1f)
    val train = lerp(route[passed].position, route[minOf(passed + 1, route.lastIndex)].position, hop)
    val zoom = 1f - 0.15f * sin(PI.toFloat() * hop)
    val camera = MapCamera(train, zoom, size, density, bottomPanelHeight)
    val unit = camera.unit
    val origin = camera.origin
    fun screen(point: Offset) = camera.toScreen(point)

    // Resources hand back a 1×1 placeholder until the image has loaded.
    if (map.width > 1) {
        val imageScale = unit * MapWidth / map.width
        withTransform({
            translate(origin.x, origin.y)
            scale(imageScale, imageScale, pivot = Offset.Zero)
        }) { drawImage(map) }
    }

    when (phase) {
        JourneyPhase.Riding -> {
            // The trail starts at the edge of the ring rather than across its black centre.
            val travelled = (train - from).getDistance()
            if (travelled > RingRadius) {
                val start = screen(from + (train - from) * (RingRadius / travelled))
                drawLine(Color.White.copy(alpha = 0.2f), start, screen(train), 12 * unit, StrokeCap.Round)
                drawLine(Color.White.copy(alpha = 0.9f), start, screen(train), 4 * unit, StrokeCap.Round)
            }
            drawHalo(screen(train), 26 * unit, alpha = 0.6f)
            drawCircle(Color.White, 7 * unit, screen(train))
        }
        JourneyPhase.Finished -> drawHalo(screen(from), 44 * unit, alpha = 0.45f)
        JourneyPhase.Listening -> {
            if (stationGlow > 0f) drawStationGlow(screen(from), unit, stationGlow)
            if (arrivalPulse < 1f) {
                drawCircle(
                    color = Color.White.copy(alpha = 1f - arrivalPulse),
                    radius = RingRadius * (1f + arrivalPulse) * unit,
                    center = screen(from),
                    style = Stroke(3 * unit),
                )
            }
        }
    }
}

/**
 * Where the map sits on a screen of [size] px with the camera on map point [point] at [zoom]:
 * [point] stays at the focal point (centred, 55% down the area above the bottom panel, so the label
 * baked in above each ring stays visible), clamped so the image always covers the screen.
 * Shared by the map and by what sits on top of it in screen space (the station's photo box).
 */
internal class MapCamera(point: Offset, zoom: Float, size: Size, density: Float, bottomPanelHeight: Float) {
    /** Pixels per map unit, never less than what covers the screen. */
    val unit = maxOf(density * zoom, size.width / MapWidth, size.height / MapHeight)

    /** Where map point (0, 0) is on screen, in px. */
    val origin: Offset

    init {
        val focal = Offset(size.width / 2, 0.55f * (size.height - bottomPanelHeight))
        fun clamp(camera: Float, anchor: Float, view: Float, length: Float) =
            camera.coerceAtLeast(anchor / unit).coerceAtMost(length - (view - anchor) / unit)
        origin = Offset(
            focal.x - clamp(point.x, focal.x, size.width, MapWidth) * unit,
            focal.y - clamp(point.y, focal.y, size.height, MapHeight) * unit,
        )
    }

    fun toScreen(point: Offset) = origin + point * unit
}

/**
 * Light coming from the middle of the station at [center]: brightest in the ring's dark centre,
 * softer past the ring, fading out by [GlowReachMin]–[GlowReachMax]. [strength], from 0 (none) to
 * 1 (fullest), sets both how bright it is and how far it reaches.
 */
private fun DrawScope.drawStationGlow(center: Offset, unit: Float, strength: Float) {
    val radius = (GlowReachMin + (GlowReachMax - GlowReachMin) * strength) * unit
    fun white(alpha: Float) = Color.White.copy(alpha = alpha * strength)
    drawCircle(
        // Fades to clear white, not Color.Transparent (clear black): Android blends gradient
        // colours unpremultiplied, so fading to black would grey the glow and dull the ring.
        brush = Brush.radialGradient(
            0f to white(0.8f),
            HoleRadius * unit / radius to white(0.35f),
            RingRadius * unit / radius to white(0.3f),
            1f to white(0f),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
    )
}

private fun DrawScope.drawHalo(center: Offset, radius: Float, alpha: Float) = drawCircle(
    brush = Brush.radialGradient(listOf(Color.White.copy(alpha = alpha), Color.Transparent), center, radius),
    radius = radius,
    center = center,
)
