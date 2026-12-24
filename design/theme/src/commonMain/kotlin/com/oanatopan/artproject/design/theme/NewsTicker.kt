package com.oanatopan.artproject.design.theme

import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Height of the [NewsTicker] band. */
val NewsTickerHeight = 36.dp

/**
 * How much of the top of the screen, just under the status bar, the app's [NewsTicker] covers.
 * [ScreenTopBar] and the title screen's wordmark move down by this much so they stay clear of it.
 * 0 where no ticker is shown (a screen's own previews).
 */
val LocalNewsTickerHeight = staticCompositionLocalOf { 0.dp }

/** How fast the text moves left, per second. */
private val TickerSpeed = 64.dp

/** Space between the end of the text and its next pass, with [TickerSeparator] in the middle. */
private val TickerGap = 56.dp

private const val TickerSeparator = "•"

/** Where the start of the text is when the app opens, so the band isn't empty at first. */
private val TickerLead = 16.dp

/**
 * A white band with black [text] moving across it from right to left and round again, like the
 * ticker along the bottom of a news channel (Oana, 2026-12-19: the help line, at the top of every
 * screen). The text loops with no gap in the motion, however wide the screen. A tap anywhere on it
 * calls [onClick]; [onClickLabel] tells screen readers what that does.
 *
 * The text is drawn, not laid out, so the motion only redraws the band: nothing recomposes.
 *
 * With animations turned off (Android's "Remove animations"), the text stands still instead,
 * shrunk onto up to two lines so all of it can be read.
 */
@Composable
fun NewsTicker(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onClickLabel: String? = null,
) {
    // null on the very first frame, until it's known: the white band alone.
    val stillText by produceState<Boolean?>(initialValue = null) {
        value = coroutineContext[MotionDurationScale]?.scaleFactor == 0f
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(NewsTickerHeight)
            .background(SumarTheme.colors.readingBox)
            .clickable(onClickLabel = onClickLabel, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        when (stillText) {
            false -> ScrollingText(text = text, modifier = Modifier.fillMaxSize())
            true -> BasicText(
                text = text,
                style = SumarTheme.typography.body.copy(color = SumarTheme.colors.content, textAlign = TextAlign.Center),
                maxLines = 2,
                autoSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = 16.sp),
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            null -> Unit
        }
    }
}

@Composable
private fun ScrollingText(text: String, modifier: Modifier = Modifier) {
    val style = SumarTheme.typography.body
    val color = SumarTheme.colors.content
    val measurer = rememberTextMeasurer()
    val line = remember(measurer, text, style) { measurer.measure(text, style, softWrap = false, maxLines = 1) }
    val separator = remember(measurer, style) { measurer.measure(TickerSeparator, style, softWrap = false, maxLines = 1) }

    val density = LocalDensity.current
    val gapPx = with(density) { TickerGap.toPx() }
    val leadPx = with(density) { TickerLead.toPx() }
    val speedPx = with(density) { TickerSpeed.toPx() }
    // One pass of the text and the gap after it: moving left by this much looks the same as not moving.
    val period = line.size.width + gapPx

    // How far the text has moved left, from 0 up to one period and round again. Read only while
    // drawing, so each frame redraws the band and nothing else.
    val offset = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(period, speedPx) {
        var last = withInfiniteAnimationFrameNanos { it }
        while (true) {
            withInfiniteAnimationFrameNanos { now ->
                offset.floatValue = (offset.floatValue + (now - last) / 1_000_000_000f * speedPx) % period
                last = now
            }
        }
    }

    Box(
        modifier = modifier
            .semantics { contentDescription = text }
            // Its own layer, so the redraws don't reach the screen underneath; clipped to the band.
            .graphicsLayer { clip = true }
            .drawBehind {
                val lineY = (size.height - line.size.height) / 2f
                val separatorY = (size.height - separator.size.height) / 2f
                // The pass that ends nearest the left edge, then one pass after another to the right edge.
                var x = (leadPx - offset.floatValue) % period
                if (x > 0f) x -= period
                while (x < size.width) {
                    drawText(line, color = color, topLeft = Offset(x, lineY))
                    val separatorX = x + line.size.width + (gapPx - separator.size.width) / 2f
                    drawText(separator, color = color, topLeft = Offset(separatorX, separatorY))
                    x += period
                }
            },
    )
}

@Preview
@Composable
private fun NewsTickerPreview() {
    SumarTheme {
        NewsTicker(
            text = "Violența domestică nu este o problemă privată, iar ajutorul este la un apel distanță 0800 500 333",
            onClick = {},
        )
    }
}
