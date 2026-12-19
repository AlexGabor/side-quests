package com.oanatopan.artproject.design.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Height of the bar under the status bar. */
private val TopBarHeight = 56.dp

/**
 * The bar at the top of every screen but the title screen, first drawn for the journey: the back
 * chevron on the left and the screen's [title] in a station label in the middle, just under the
 * status bar.
 *
 * The title keeps clear of the chevron, and is cut short with "…" if it's ever too long for the
 * space. [titleVisible] fades it out and back in.
 */
@Composable
fun ScreenTopBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    titleVisible: Boolean = true,
) {
    ScreenTopBar(onBackClick = onBackClick, modifier = modifier, titleVisible = titleVisible) {
        TitleLabel(text = title)
    }
}

/**
 * The same bar with any [title] in the middle: the journey puts the station's name tag there and
 * hides it while the metro is moving ([titleVisible]); it fades out and back in.
 */
@Composable
fun ScreenTopBar(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    titleVisible: Boolean = true,
    title: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .height(TopBarHeight),
    ) {
        BackButton(
            onClick = onBackClick,
            modifier = Modifier.align(Alignment.CenterStart),
        )
        AnimatedVisibility(
            visible = titleVisible,
            // The chevron's 48dp touch target plus a gap, on both sides so the title stays centred.
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 56.dp),
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            title()
        }
    }
}
