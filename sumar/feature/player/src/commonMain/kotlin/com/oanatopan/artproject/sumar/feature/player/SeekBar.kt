package com.oanatopan.artproject.sumar.feature.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.SumarTheme
import com.oanatopan.artproject.design.theme.cd_seek
import org.jetbrains.compose.resources.stringResource
import kotlin.math.exp
import kotlin.math.roundToInt

// Sizes from Figma's "audio-progress-bar" (the Tactile Progress Scrubber): idle, then while dragging
// ("Active / Scrubbing"). The journey's "Audio Bar & Controls" uses the idle sizes.

/** Height of the strip that takes taps and drags: Figma's 20dp "track-wrapper". The line is centred in it. */
private val SeekBarHeight = 20.dp
private val LineThickness = 4.dp
private val LineThicknessDragging = 6.dp
private val KnobSize = 12.dp
private val KnobSizeDragging = 16.dp
/** The knob's border is drawn inside its edge, as in Figma. */
private val KnobBorder = 1.5.dp
private val KnobBorderDragging = 2.dp

/** The knob's drop shadow: black at 20%, 2dp down, 4dp blur. */
private const val KnobShadowAlpha = 0.2f
private val KnobShadowOffsetY = 2.dp
private val KnobShadowBlur = 4.dp
private const val KnobShadowSteps = 12

/** The time bubble above the knob while dragging. */
private val BubblePaddingHorizontal = 8.dp
private val BubblePaddingVertical = 4.dp
private val BubbleCorner = 6.dp
/**
 * From the line's centre up to the bubble's bottom edge. Figma: half the 20dp strip, the 16dp gap
 * above it, and the 7dp at the bottom of the tooltip box, where the 3dp pointer hangs.
 */
private val BubbleBottomAboveLine = 33.dp
private val PointerWidth = 6.93.dp
private val PointerHeight = 3.dp

/** The colours of a [SeekBar]: one of [SeekBarDefaults]' sets. */
@Immutable
internal data class SeekBarColors(
    /** The part of the line already played. */
    val fill: Color,
    /** The part still to come. */
    val track: Color,
    val knob: Color,
    val knobBorder: Color,
    /** The bubble with the time, shown above the knob while dragging, and its text. */
    val bubble: Color,
    val onBubble: Color,
)

internal object SeekBarDefaults {
    /** On the journey's black Audio Bar: Figma's "Audio Bar & Controls" (white line on grey, purple knob). */
    @Composable
    @ReadOnlyComposable
    fun audioBarColors(): SeekBarColors = with(SumarTheme.colors) {
        SeekBarColors(
            fill = onAudioBar,
            track = audioBarTrack,
            knob = audioBarKnob,
            knobBorder = audioBarTrack,
            // Not drawn in Figma on black: the light reference uses the line's fill for the bubble.
            bubble = onAudioBar,
            onBubble = audioBar,
        )
    }

    /** On a light surface, like an open announcement's white box: Figma's "audio-progress-bar" as drawn. */
    @Composable
    @ReadOnlyComposable
    fun lightColors(): SeekBarColors = with(SumarTheme.colors) {
        SeekBarColors(
            fill = scrubberInk,
            track = scrubberTrack,
            knob = scrubberInk,
            knobBorder = Color.White,
            bubble = scrubberInk,
            onBubble = Color.White,
        )
    }
}

/**
 * The progress line with a round knob on it (Figma's "Tactile Progress Scrubber"). Drag the knob
 * (or anywhere along the line), or tap a point on the line, to jump there in the recording.
 *
 * While a finger drags, the line thickens (4 → 6dp), the knob grows (12 → 16dp) and follows the
 * finger, and a bubble above it shows the time under the finger. [onScrub] reports that second too,
 * so the caller can show it; the audio only jumps when the finger lifts ([onSeek]), then [onScrub]
 * gets null. A tap jumps straight away. Nothing reacts until the length is known
 * ([durationSeconds] > 0).
 *
 * The knob's centre sits at the end of the filled part, so at 0:00 and at the end it overhangs the
 * line by half its width, as in Figma. The bubble draws outside the bar, over whatever is above it.
 *
 * Screen readers see it as an adjustable progress bar: swiping up/down moves it in steps.
 */
@Composable
internal fun SeekBar(
    positionSeconds: Int,
    durationSeconds: Int,
    onSeek: (seconds: Int) -> Unit,
    colors: SeekBarColors,
    modifier: Modifier = Modifier,
    onScrub: (seconds: Int?) -> Unit = {},
) {
    val seek by rememberUpdatedState(onSeek)
    val scrub by rememberUpdatedState(onScrub)
    var dragSeconds by remember { mutableStateOf<Int?>(null) }
    // The last dragged second, kept so the bubble still shows it while it fades out.
    var bubbleSeconds by remember { mutableIntStateOf(0) }
    val enabled = durationSeconds > 0
    val shownSeconds = dragSeconds ?: positionSeconds
    val fraction = progressFraction(shownSeconds, durationSeconds)

    // 0 idle, 1 dragging. The line, the knob and the bubble all move with it.
    val dragging by animateFloatAsState(if (dragSeconds != null) 1f else 0f)
    val textMeasurer = rememberTextMeasurer()
    val bubbleStyle = SumarTheme.typography.timestampBubble.copy(color = colors.onBubble)
    val label = stringResource(Res.string.cd_seek)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(SeekBarHeight)
            .pointerInput(durationSeconds) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset -> seek(secondsAt(offset.x, size.width, durationSeconds)) }
            }
            .pointerInput(durationSeconds) {
                if (!enabled) return@pointerInput
                fun update(x: Float) {
                    val seconds = secondsAt(x, size.width, durationSeconds)
                    dragSeconds = seconds
                    bubbleSeconds = seconds
                    scrub(seconds)
                }
                detectHorizontalDragGestures(
                    onDragStart = { offset -> update(offset.x) },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        update(change.position.x)
                    },
                    onDragEnd = {
                        dragSeconds?.let(seek)
                        dragSeconds = null
                        scrub(null)
                    },
                    onDragCancel = {
                        dragSeconds = null
                        scrub(null)
                    },
                )
            }
            .semantics {
                contentDescription = label
                stateDescription = "${formatTime(shownSeconds)} / ${formatTime(durationSeconds)}"
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = shownSeconds.toFloat(),
                    range = 0f..durationSeconds.coerceAtLeast(1).toFloat(),
                )
                if (enabled) {
                    setProgress { target ->
                        seek(target.roundToInt().coerceIn(0, durationSeconds))
                        true
                    }
                }
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val y = size.height / 2
            val knobX = size.width * fraction

            // The line: rounded ends, the played part filled from the left up to the knob.
            val thickness = lerp(LineThickness, LineThicknessDragging, dragging).toPx()
            val corner = CornerRadius(thickness / 2)
            val lineTop = Offset(0f, y - thickness / 2)
            drawRoundRect(colors.track, lineTop, Size(size.width, thickness), corner)
            if (knobX > 0f) drawRoundRect(colors.fill, lineTop, Size(knobX, thickness), corner)

            // The knob, with its shadow under it and its border inside its edge.
            val knobCenter = Offset(knobX, y)
            val knobRadius = lerp(KnobSize, KnobSizeDragging, dragging).toPx() / 2
            val border = lerp(KnobBorder, KnobBorderDragging, dragging).toPx()
            drawKnobShadow(knobCenter, knobRadius)
            drawCircle(colors.knob, knobRadius, knobCenter)
            drawCircle(colors.knobBorder, knobRadius - border / 2, knobCenter, style = Stroke(border))

            if (dragging > 0f) {
                drawTimeBubble(
                    text = formatTime(bubbleSeconds),
                    knobX = knobX,
                    lineY = y,
                    colors = colors,
                    style = bubbleStyle,
                    alpha = dragging,
                    textMeasurer = textMeasurer,
                )
            }
        }
    }
}

/**
 * Figma's drop shadow under the knob, drawn as a soft disc: [KnobShadowBlur] is a CSS-style blur
 * (σ = half of it), so the edge fades along a Gaussian. Shared code only, no platform blur.
 */
private fun DrawScope.drawKnobShadow(knobCenter: Offset, knobRadius: Float) {
    val sigma = KnobShadowBlur.toPx() / 2
    val outer = knobRadius + 3 * sigma
    val center = knobCenter + Offset(0f, KnobShadowOffsetY.toPx())
    val stops = Array(KnobShadowSteps + 1) { i ->
        val t = i / KnobShadowSteps.toFloat()
        val alpha = KnobShadowAlpha * gaussianCdf((knobRadius - outer * t) / sigma)
        t to Color.Black.copy(alpha = alpha)
    }
    drawCircle(Brush.radialGradient(*stops, center = center, radius = outer), outer, center)
}

/** The bubble with [text], its pointer touching the knob, kept within the bar's width. */
private fun DrawScope.drawTimeBubble(
    text: String,
    knobX: Float,
    lineY: Float,
    colors: SeekBarColors,
    style: TextStyle,
    alpha: Float,
    textMeasurer: TextMeasurer,
) {
    val layout = textMeasurer.measure(text, style)
    val paddingX = BubblePaddingHorizontal.toPx()
    val paddingY = BubblePaddingVertical.toPx()
    val corner = BubbleCorner.toPx()
    val width = layout.size.width + 2 * paddingX
    val height = layout.size.height + 2 * paddingY
    val bottom = lineY - BubbleBottomAboveLine.toPx()
    val left = (knobX - width / 2).coerceIn(0f, (size.width - width).coerceAtLeast(0f))

    drawRoundRect(colors.bubble, Offset(left, bottom - height), Size(width, height), CornerRadius(corner), alpha = alpha)
    drawText(layout, topLeft = Offset(left + paddingX, bottom - height + paddingY), alpha = alpha)

    val pointerX = knobX.coerceIn(left + corner, left + width - corner)
    val halfPointer = PointerWidth.toPx() / 2
    val pointer = Path().apply {
        // Starts half a pixel inside the bubble so no hairline shows between them.
        moveTo(pointerX - halfPointer, bottom - 0.5f)
        lineTo(pointerX + halfPointer, bottom - 0.5f)
        lineTo(pointerX, bottom + PointerHeight.toPx())
        close()
    }
    drawPath(pointer, colors.bubble, alpha = alpha)
}

/** Share of a normal distribution below [x] standard deviations (logistic approximation, within 1%). */
private fun gaussianCdf(x: Float): Float = 1f / (1f + exp(-1.702f * x))

/** The second at [x] pixels along a line [width] pixels wide. */
private fun secondsAt(x: Float, width: Int, durationSeconds: Int): Int =
    if (width <= 0) 0 else ((x / width).coerceIn(0f, 1f) * durationSeconds).roundToInt()
