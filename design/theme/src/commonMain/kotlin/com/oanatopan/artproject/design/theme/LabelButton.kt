package com.oanatopan.artproject.design.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Width of the white border around every label box. */
private val LabelBorder = 3.dp

/**
 * How big a [LabelButton] is.
 *
 * - [Large]: START / CONTINUĂ on the title screen (32sp).
 * - [Medium]: the main action at the bottom of the intro and of a finished station (24sp).
 * - [Regular]: everything else, the same size as the screen titles (20sp).
 */
enum class LabelButtonSize(internal val horizontalPadding: Dp, internal val verticalPadding: Dp) {
    Regular(horizontalPadding = 16.dp, verticalPadding = 6.dp),
    Medium(horizontalPadding = 24.dp, verticalPadding = 10.dp),
    Large(horizontalPadding = 40.dp, verticalPadding = 12.dp),
}

/**
 * A button styled like the station label at the top of the journey screen, which in turn copies
 * the label boxes of the first map art: black fill, 3dp white border, square corners, white text.
 * As wide as its label. Every button in the app is one of these.
 *
 * With large text set on the phone, a label too wide for the screen goes onto a second line, and
 * shrinks only if that's not enough ([FittedText]).
 */
@Composable
fun LabelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: LabelButtonSize = LabelButtonSize.Regular,
) {
    Box(
        modifier = modifier
            .labelBox()
            .clickable(onClick = onClick)
            .padding(horizontal = size.horizontalPadding, vertical = size.verticalPadding),
        contentAlignment = Alignment.Center,
    ) {
        FittedText(
            text = text,
            style = when (size) {
                LabelButtonSize.Regular -> SumarTheme.typography.buttonSmall
                LabelButtonSize.Medium -> SumarTheme.typography.buttonMedium
                LabelButtonSize.Large -> SumarTheme.typography.buttonLarge
            },
            color = SumarTheme.colors.onLabel,
            maxLines = 2,
        )
    }
}

/**
 * A screen's title in a station label: the [LabelButton] look at its regular size, not clickable.
 * Always one line; it shrinks if it's too long for the space.
 */
@Composable
fun TitleLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    FittedText(
        text = text,
        style = SumarTheme.typography.buttonSmall,
        color = SumarTheme.colors.onLabel,
        maxLines = 1,
        modifier = modifier
            .labelBox()
            .padding(
                horizontal = LabelButtonSize.Regular.horizontalPadding,
                vertical = LabelButtonSize.Regular.verticalPadding,
            ),
    )
}

/**
 * The station label's box: black fill and a 3dp white border, square corners. Put the padding
 * after it; the border is drawn inside the bounds.
 */
fun Modifier.labelBox(colors: Colors = SumarColors): Modifier =
    background(colors.label).border(LabelBorder, colors.onLabel)
