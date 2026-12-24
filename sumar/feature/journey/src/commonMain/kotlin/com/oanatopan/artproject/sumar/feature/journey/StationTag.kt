package com.oanatopan.artproject.sumar.feature.journey

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/**
 * Width of a station's name tag over its ring, as in Oana's sketch (2026-12-19): about 1.3× the
 * 112 dp it had as the top bar's title.
 */
private val TagWidth = 148.dp

/** The tag art is 600 × 357 px: a box (the top 251 px, border included) with a pointer under it. */
private val TagHeight = TagWidth * 357f / 600f

/**
 * The tip of the pointer, as a share of the art's width and height (centred, 352 px down; the same
 * on all seven tags). The tag is placed by it and grows out of it.
 */
private val PointerTip = TransformOrigin(0.5f, 352f / 357f)

/** From the tip of the pointer to the top of the station's ring, on screen, whatever the zoom. */
private val TagGap = 12.dp

/**
 * About how long the pop takes, overshoot and settling included (the spring below has no fixed
 * length). The station's toy waits this long after the tag starts to pop, so it comes in once the
 * tag is up (Oana, 2026-12-19).
 */
internal const val TagPopMillis = 450

/** The way back into the pointer: the tag swells a touch, then shrinks away (an ease-in "back"). */
private const val ShrinkMillis = 300
private val ShrinkEasing = CubicBezierEasing(0.36f, 0f, 0.66f, -0.56f)

/**
 * [station]'s name tag from the designer (CRISTINA, MARIA, …), standing over its ring with the
 * pointer down at it (Oana's sketch, 2026-12-19; until then it was the top bar's title). Wherever
 * the camera has put the ring, the pointer's tip stays [TagGap] above it, and follows it frame by
 * frame while the camera zooms: [zoom] is the camera's zoom, read only as the tag is placed.
 *
 * Once [shown], after [popDelayMillis], the tag pops up out of its pointer's tip: it grows from
 * nothing, overshoots a little and settles. When it stops being shown, it shrinks back into the
 * tip. Screen readers read the station's name.
 */
@Composable
internal fun StationTagOverlay(
    station: Station,
    shown: Boolean,
    popDelayMillis: Int,
    bottomPanelHeight: Dp,
    zoom: () -> Float,
    modifier: Modifier = Modifier,
) {
    // 0 = shrunk into the tip, 1 = full size (a little over 1 at the top of the pop).
    val scale = remember { Animatable(0f) }
    LaunchedEffect(station, shown) {
        if (shown) {
            // With Android's "Remove animations" on, no wait either.
            val motionScale = coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
            delay((popDelayMillis * motionScale).toLong())
            scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow))
        } else {
            scale.animateTo(0f, tween(ShrinkMillis, easing = ShrinkEasing))
        }
    }
    // Off the screen, and so off screen readers, once it has shrunk away (during the rides).
    val gone by remember(shown) { derivedStateOf { !shown && scale.value == 0f } }
    if (gone) return

    Layout(
        content = {
            Image(
                painter = painterResource(station.tag),
                contentDescription = stringResource(station.name),
                modifier = Modifier
                    .size(TagWidth, TagHeight)
                    .graphicsLayer {
                        val s = scale.value
                        scaleX = s
                        scaleY = s
                        // Clear while it's still a speck, so the pop doesn't start as a white dot.
                        alpha = (s * 4f).coerceIn(0f, 1f)
                        transformOrigin = PointerTip
                    },
            )
        },
        modifier = modifier.fillMaxSize(),
    ) { measurables, constraints ->
        val tag = measurables.single().measure(Constraints())
        layout(constraints.maxWidth, constraints.maxHeight) {
            // The same camera as the map's (`drawJourneyMap`) while the metro is parked.
            val screen = Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
            val ring = station.position
            val camera = MapCamera(ring, zoom(), screen, density, bottomPanelHeight.toPx())
            val tip = camera.toScreen(ring) - Offset(0f, RingRadius * camera.unit + TagGap.toPx())
            tag.place(
                x = (tip.x - tag.width * PointerTip.pivotFractionX).roundToInt(),
                y = (tip.y - tag.height * PointerTip.pivotFractionY).roundToInt(),
            )
        }
    }
}
