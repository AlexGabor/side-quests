package com.oanatopan.artproject.design.theme

import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Space inside a [readingBox], and between it and the sides of the screen. */
val ReadingBoxPadding = 20.dp

/**
 * The white box behind anything to read on the [SkyBackground]: the intro's paragraphs, the
 * credits, an open announcement. Square corners, like the station labels, and no border. Text on
 * it is [Colors.content] (black). Pad it by [ReadingBoxPadding] after this.
 */
fun Modifier.readingBox(colors: Colors = SumarColors): Modifier = background(colors.readingBox)
