package com.oanatopan.artproject.sumar.feature.journey

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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

/** Radius of the dark centre of a station ring in the art, in map units (measured on all nine). */
private const val HoleRadius = 9.2f

/**
 * How much closer the camera is while a station's story plays than at today's distance (zoom 1),
 * which is kept for after its audio and for the rides (product owner, 2026-12-13: "distanța de
 * acum e bună pentru zoom out, va trebui să se apropie și mai mult pentru zoom in").
 */
internal const val CloseUpZoom = 1.6f

/** The camera's zoom for [closeUp]: 0 is today's distance, 1 the close-up on a station. */
internal fun cameraZoom(closeUp: Float): Float = 1f + (CloseUpZoom - 1f) * closeUp

/** How far the glow from a listening station reaches at its faintest and its fullest, in map units. */
private const val GlowReachMin = 26f
private const val GlowReachMax = 46f

/**
 * Draws the map with the camera on a "train" dot at [position] along the route, counted in
 * stations: 0 is Stație 1, 2.5 is halfway from Stație 3 to Stație 4, −1 is ring 0, 7 is ring 8
 * ([trackPoint]). Mid-ride the view zooms out a little. While the metro comes in from ring 0
 * ([JourneyPhase.Entering]) the camera waits at Stație 1 instead, so the train arrives from off
 * screen, and at the end it waits at Stație 7 while the metro leaves alone for ring 8
 * ([JourneyPhase.Leaving]). [closeUp] zooms in on a station while its
 * story plays (0 = today's distance, 1 = [CloseUpZoom]).
 * Plus the overlays for [phase]: the trail from the ring the train left to the train, the glow on
 * a finished station, the pulse on arrival and, after it, the light that breathes out from the
 * middle of the station while its audio is on ([stationGlow], 0 = none, 1 = fullest). Then the
 * toy and the backpack ([luggage], see [drawLuggage]), under the train dot, so the backpack goes
 * into the dot as the metro pulls away.
 *
 * The camera depends on [position], [phase] and [closeUp] alone, which are always exactly where
 * the ride is. So no frame can show a value left over from an earlier ride, however a device
 * orders frames and coroutines.
 *
 * The camera keeps the current point at the focal point (centred, 55% down the area above the
 * bottom panel), clamped so the image always covers the screen. Called from the draw phase, so
 * animation frames only redraw.
 */
internal fun DrawScope.drawJourneyMap(
    map: ImageBitmap,
    station: Int,
    position: Float,
    phase: JourneyPhase,
    closeUp: Float,
    arrivalPulse: Float,
    stationGlow: Float,
    luggage: Luggage,
    bottomPanelHeight: Float,
) {
    val here = route[station].position
    val train = trackPoint(position)
    val entering = phase == JourneyPhase.Entering
    // On the way in and at the end, the camera stays on the station while the metro moves.
    val cameraOnStation = entering || phase == JourneyPhase.Leaving
    // How far along the ride from `station` the train is (0 when parked, and while it comes in).
    val hop = if (phase == JourneyPhase.Riding) (position - station).coerceIn(0f, 1f) else 0f
    val zoom = (1f - 0.15f * sin(PI.toFloat() * hop)) * cameraZoom(closeUp)
    val camera = MapCamera(if (cameraOnStation) here else train, zoom, size, density, bottomPanelHeight)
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
        JourneyPhase.Packing, JourneyPhase.Finished -> drawHalo(screen(here), 44 * unit, alpha = 0.45f)
        JourneyPhase.Listening -> {
            if (stationGlow > 0f) drawStationGlow(screen(here), unit, stationGlow)
            if (arrivalPulse < 1f) {
                drawCircle(
                    color = Color.White.copy(alpha = 1f - arrivalPulse),
                    radius = RingRadius * (1f + arrivalPulse) * unit,
                    center = screen(here),
                    style = Stroke(3 * unit),
                )
            }
        }
        JourneyPhase.Entering, JourneyPhase.Riding, JourneyPhase.Leaving -> Unit
    }

    drawLuggage(luggage, camera, here, train, phase, hop)

    // The metro on the track: on the way in, on a ride, and leaving at the end.
    if (phase.moving) {
        // From the ring the train left: this station, or ring 0 on the way in. The trail
        // starts at the edge of that ring rather than across its black centre.
        val from = if (entering) MetroEntry else here
        val travelled = (train - from).getDistance()
        if (travelled > RingRadius) {
            val start = screen(from + (train - from) * (RingRadius / travelled))
            drawLine(Color.White.copy(alpha = 0.2f), start, screen(train), 12 * unit, StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.9f), start, screen(train), 4 * unit, StrokeCap.Round)
        }
        drawHalo(screen(train), 26 * unit, alpha = 0.6f)
        drawCircle(Color.White, 7 * unit, screen(train))
    }
}

/**
 * Where the map sits on a screen of [size] px with the camera on map point [point] at [zoom]:
 * [point] stays at the focal point (centred, 55% down the area above the bottom panel, a little
 * below the middle and clear of the title bar), clamped so the image always covers the screen.
 * Shared by the map and by what's drawn with it at a fixed size on screen (the toy and the backpack).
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
