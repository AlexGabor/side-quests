package com.oanatopan.artproject.design.theme

import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/** The smallest [FittedText] goes, before the phone's own text size is applied. */
private val SmallestFittedSize = 8.sp

/**
 * Short text in a big face (a button's label, a screen's title, the wordmark) that stays whole at
 * any text size set on the phone (2026-12-22). It takes up to [maxLines] centred lines at
 * [style]'s size. Only if it still doesn't fit, or a word would be broken in two, does it shrink,
 * 1sp at a time, until it does.
 */
@Composable
fun FittedText(
    text: String,
    style: TextStyle,
    color: Color,
    maxLines: Int,
    modifier: Modifier = Modifier,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = LocalTextStyle.current.merge(style).copy(color = color, textAlign = TextAlign.Center),
        overflow = TextOverflow.Ellipsis,
        maxLines = maxLines,
        autoSize = WholeWordsAutoSize(largest = style.fontSize, smallest = SmallestFittedSize),
    )
}

/**
 * The largest size, from [largest] down to [smallest], at which all the text shows with no word
 * broken across lines. (Compose's own `TextAutoSize.StepBased` accepts "CONTINU / Ă".)
 */
private data class WholeWordsAutoSize(
    private val largest: TextUnit,
    private val smallest: TextUnit,
) : TextAutoSize {
    override fun TextAutoSizeLayoutScope.getFontSize(constraints: Constraints, text: AnnotatedString): TextUnit {
        var size = largest.value
        while (size > smallest.value) {
            if (performLayout(constraints, text, size.sp).showsWholeWords(text)) return size.sp
            size -= 1f
        }
        return smallest
    }
}

private fun TextLayoutResult.showsWholeWords(text: AnnotatedString): Boolean {
    if (hasVisualOverflow || isLineEllipsized(lineCount - 1)) return false
    // Every line but the last has to end at a space.
    return (0 until lineCount - 1).all { line -> text[getLineEnd(line) - 1].isWhitespace() }
}
