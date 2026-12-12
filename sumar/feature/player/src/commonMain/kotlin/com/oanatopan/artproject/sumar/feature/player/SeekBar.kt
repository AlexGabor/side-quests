package com.oanatopan.artproject.sumar.feature.player

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.SumarTheme
import com.oanatopan.artproject.design.theme.cd_seek
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/** Height of the strip that takes taps and drags. The line itself is [LineThickness], centred in it. */
private val SeekBarHeight = 24.dp
private val LineThickness = 4.dp
private val KnobRadius = 7.dp
private val KnobRadiusDragging = 9.dp

/**
 * The progress line with a round knob on it. Drag the knob (or anywhere along the line), or tap a
 * point on the line, to jump there in the recording.
 *
 * While a finger drags, the knob follows it and [onScrub] reports the second under it, so the
 * caller can show that time; the audio only jumps when the finger lifts ([onSeek]), then [onScrub]
 * gets null. A tap jumps straight away. Nothing reacts until the length is known
 * ([durationSeconds] > 0).
 *
 * Screen readers see it as an adjustable progress bar: swiping up/down moves it in steps.
 *
 * [trackColor] is the unfilled part of the line: plain white in Figma, on the Audio Bar's cream.
 * On a white box it has to be something else, or the line vanishes.
 */
@Composable
internal fun SeekBar(
    positionSeconds: Int,
    durationSeconds: Int,
    onSeek: (seconds: Int) -> Unit,
    modifier: Modifier = Modifier,
    onScrub: (seconds: Int?) -> Unit = {},
    trackColor: Color = Color.White,
) {
    val seek by rememberUpdatedState(onSeek)
    val scrub by rememberUpdatedState(onScrub)
    var dragSeconds by remember { mutableStateOf<Int?>(null) }
    val enabled = durationSeconds > 0
    val shownSeconds = dragSeconds ?: positionSeconds
    val fraction = progressFraction(shownSeconds, durationSeconds)

    val knobRadius by animateDpAsState(if (dragSeconds != null) KnobRadiusDragging else KnobRadius)
    val fillColor = SumarTheme.colors.secondaryAction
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
            val stroke = LineThickness.toPx()
            val y = size.height / 2
            // Inset by half the stroke so the round ends stay inside, like the old progress line.
            val start = stroke / 2
            val end = size.width - stroke / 2
            val knobX = start + (end - start) * fraction
            drawLine(trackColor, Offset(start, y), Offset(end, y), stroke, StrokeCap.Round)
            if (fraction > 0f) drawLine(fillColor, Offset(start, y), Offset(knobX, y), stroke, StrokeCap.Round)
            drawCircle(fillColor, radius = knobRadius.toPx(), center = Offset(knobX, y))
        }
    }
}

/** The second at [x] pixels along a line [width] pixels wide. */
private fun secondsAt(x: Float, width: Int, durationSeconds: Int): Int =
    if (width <= 0) 0 else ((x / width).coerceIn(0f, 1f) * durationSeconds).roundToInt()
