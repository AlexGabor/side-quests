package com.oanatopan.artproject.design.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.painterResource

/**
 * The night sky behind every screen except the journey (which has its own map with the stations):
 * the main-screen art (`mama_noastra_MAIN_SCREEN`, 2026-12-13), a square scaled to the screen's
 * height and centred, which keeps its constellation in view. The same on the title, intro,
 * announcements and credits, so moving between them only changes what's on top. [content] is
 * drawn over it.
 */
@Composable
fun SkyBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier.fillMaxSize().background(SumarTheme.colors.sky)) {
        Image(
            painter = painterResource(Res.drawable.sky_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        content()
    }
}
