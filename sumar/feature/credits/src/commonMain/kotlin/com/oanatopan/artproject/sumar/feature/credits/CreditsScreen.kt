package com.oanatopan.artproject.sumar.feature.credits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.oanatopan.artproject.design.theme.ReadingBoxPadding
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.ScreenTopBar
import com.oanatopan.artproject.design.theme.SkyBackground
import com.oanatopan.artproject.design.theme.SumarTheme
import com.oanatopan.artproject.design.theme.credits_title
import com.oanatopan.artproject.design.theme.readingBox
import org.jetbrains.compose.resources.stringResource

/** Names as listed under "ECHIPA" on the Figma credits screen. */
private val team = listOf("Ilinca Stihi", "Andrei Pop", "Oana Topan")

/**
 * "ECHIPA" in the top bar's station label, and the team's names in a white box right under it, on
 * the same night sky as the title screen. As in the Figma frame, the content starts just under
 * the bar rather than centred, and the rest of the screen is left to the sky.
 */
@Composable
fun CreditsScreen(
    onBackClick: () -> Unit,
) {
    SkyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        ) {
            ScreenTopBar(title = stringResource(Res.string.credits_title), onBackClick = onBackClick)
            Column(
                modifier = Modifier
                    .padding(start = ReadingBoxPadding, end = ReadingBoxPadding, top = 16.dp)
                    .fillMaxWidth()
                    .readingBox()
                    .padding(ReadingBoxPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                team.forEach { name ->
                    Text(
                        text = name,
                        style = SumarTheme.typography.body,
                        color = SumarTheme.colors.content,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun CreditsScreenPreview() {
    SumarTheme {
        CreditsScreen(onBackClick = {})
    }
}
