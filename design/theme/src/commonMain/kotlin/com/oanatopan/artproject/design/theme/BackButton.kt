package com.oanatopan.artproject.design.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.stringResource

/**
 * The chevron back button (Figma's "Back Button Bar"), on the left of [ScreenTopBar].
 * A real [IconButton] + [Icon] rather than a plain [androidx.compose.material3.Text] glyph, so it
 * gets a proper minimum touch target, ripple, and accessibility semantics for free instead of
 * being a piece of styled text that happens to be clickable.
 *
 * [tint] defaults to the light cream that reads on the night sky, which is behind every screen.
 * (Figma's teal was for the old cream screens.)
 */
@Composable
fun BackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = SumarTheme.colors.onAction,
) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBackIos,
            contentDescription = stringResource(Res.string.cd_back),
            tint = tint,
        )
    }
}
