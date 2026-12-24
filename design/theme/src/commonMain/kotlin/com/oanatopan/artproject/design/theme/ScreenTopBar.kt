package com.oanatopan.artproject.design.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Height of the bar under the status bar; taller only if very large text needs it. */
private val TopBarHeight = 56.dp

/**
 * The bar at the top of every screen but the title screen, first drawn for the journey: the back
 * chevron on the left and the screen's [title] in a station label in the middle, just under the
 * status bar and the app's [NewsTicker] ([LocalNewsTickerHeight]). With no [title] (the journey, whose station name tag stands over the station), the
 * chevron alone.
 *
 * The title keeps clear of the chevron, and shrinks if it's too long for the space (large text set
 * on the phone).
 */
@Composable
fun ScreenTopBar(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            // Below the help-line ticker that runs across the top of the app.
            .padding(top = LocalNewsTickerHeight.current)
            .heightIn(min = TopBarHeight),
    ) {
        BackButton(
            onClick = onBackClick,
            modifier = Modifier.align(Alignment.CenterStart),
        )
        if (title != null) {
            TitleLabel(
                text = title,
                // The chevron's 48dp touch target plus a gap, on both sides so the title stays centred.
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 56.dp),
            )
        }
    }
}
