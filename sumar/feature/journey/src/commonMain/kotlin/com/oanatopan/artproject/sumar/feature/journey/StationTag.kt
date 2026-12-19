package com.oanatopan.artproject.sumar.feature.journey

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * Width of a station's name tag in the top bar. The letters come out about as tall as the other
 * screens' titles (20sp).
 */
private val TagWidth = 112.dp

/** The tag art is 989 × 589 px: a box (the top 415 px, border included) with a pointer under it. */
private val TagHeight = TagWidth * 589f / 989f

/**
 * How far the tag moves down from the middle of the bar, so that its box, not the whole image, is
 * centred there: the box's centre is 207.5 px from the top of the 589 px art.
 */
private val TagShift = TagHeight * (0.5f - 207.5f / 589f)

/**
 * [station]'s name tag from the designer (CRISTINA, MARIA, …), used as the journey's title. The
 * box sits in the top bar and the pointer hangs below it, towards the station: the tag keeps its
 * full size although the bar is shorter. Screen readers read the station's name.
 */
@Composable
internal fun StationTag(station: Station, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(station.tag),
        contentDescription = stringResource(station.name),
        modifier = modifier
            .offset(y = TagShift)
            .requiredSize(TagWidth, TagHeight),
    )
}
