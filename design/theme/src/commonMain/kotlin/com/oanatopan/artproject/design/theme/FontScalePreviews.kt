package com.oanatopan.artproject.design.theme

import androidx.compose.ui.tooling.preview.Preview

/**
 * Previews on a small phone (360dp wide) at the phone's normal text size, one notch or two up, and
 * the largest Android offers. Put it on a preview instead of [Preview] to check nothing gets cut.
 */
@Preview(name = "Text 100%", widthDp = 360, heightDp = 640, fontScale = 1f)
@Preview(name = "Text 130%", widthDp = 360, heightDp = 640, fontScale = 1.3f)
@Preview(name = "Text 200%", widthDp = 360, heightDp = 640, fontScale = 2f)
annotation class FontScalePreviews
