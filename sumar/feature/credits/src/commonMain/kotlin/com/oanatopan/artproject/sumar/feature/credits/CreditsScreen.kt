package com.oanatopan.artproject.sumar.feature.credits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.oanatopan.artproject.design.theme.ReadingBoxPadding
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.ScreenTopBar
import com.oanatopan.artproject.design.theme.SkyBackground
import com.oanatopan.artproject.design.theme.SumarTheme
import com.oanatopan.artproject.design.theme.credits_app
import com.oanatopan.artproject.design.theme.credits_app_label
import com.oanatopan.artproject.design.theme.credits_author
import com.oanatopan.artproject.design.theme.credits_cast_1
import com.oanatopan.artproject.design.theme.credits_cast_10
import com.oanatopan.artproject.design.theme.credits_cast_11
import com.oanatopan.artproject.design.theme.credits_cast_2
import com.oanatopan.artproject.design.theme.credits_cast_3
import com.oanatopan.artproject.design.theme.credits_cast_4
import com.oanatopan.artproject.design.theme.credits_cast_5
import com.oanatopan.artproject.design.theme.credits_cast_6
import com.oanatopan.artproject.design.theme.credits_cast_7
import com.oanatopan.artproject.design.theme.credits_cast_8
import com.oanatopan.artproject.design.theme.credits_cast_9
import com.oanatopan.artproject.design.theme.credits_cast_label
import com.oanatopan.artproject.design.theme.credits_director
import com.oanatopan.artproject.design.theme.credits_director_label
import com.oanatopan.artproject.design.theme.credits_funding
import com.oanatopan.artproject.design.theme.credits_partner_1
import com.oanatopan.artproject.design.theme.credits_partner_2
import com.oanatopan.artproject.design.theme.credits_partner_3
import com.oanatopan.artproject.design.theme.credits_partner_4
import com.oanatopan.artproject.design.theme.credits_partner_5
import com.oanatopan.artproject.design.theme.credits_partner_6
import com.oanatopan.artproject.design.theme.credits_partners_label
import com.oanatopan.artproject.design.theme.credits_producer
import com.oanatopan.artproject.design.theme.credits_producer_label
import com.oanatopan.artproject.design.theme.credits_production
import com.oanatopan.artproject.design.theme.credits_radio_theatre
import com.oanatopan.artproject.design.theme.credits_show_title
import com.oanatopan.artproject.design.theme.credits_sound
import com.oanatopan.artproject.design.theme.credits_sound_label
import com.oanatopan.artproject.design.theme.credits_title
import com.oanatopan.artproject.design.theme.readingBox
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** "Actorii": the cast, in the document's order. */
private val cast = listOf(
    Res.string.credits_cast_1,
    Res.string.credits_cast_2,
    Res.string.credits_cast_3,
    Res.string.credits_cast_4,
    Res.string.credits_cast_5,
    Res.string.credits_cast_6,
    Res.string.credits_cast_7,
    Res.string.credits_cast_8,
    Res.string.credits_cast_9,
    Res.string.credits_cast_10,
    Res.string.credits_cast_11,
)

/** Each role (the label) over the one person who holds it. */
private val roles = listOf(
    Res.string.credits_sound_label to Res.string.credits_sound,
    Res.string.credits_app_label to Res.string.credits_app,
    Res.string.credits_director_label to Res.string.credits_director,
    Res.string.credits_producer_label to Res.string.credits_producer,
)

/** The production lines, set as plain text rather than as names. */
private val production = listOf(Res.string.credits_radio_theatre, Res.string.credits_production, Res.string.credits_funding)

/** "Parteneri", one per line. */
private val partners = listOf(
    Res.string.credits_partner_1,
    Res.string.credits_partner_2,
    Res.string.credits_partner_3,
    Res.string.credits_partner_4,
    Res.string.credits_partner_5,
    Res.string.credits_partner_6,
)

/**
 * "ECHIPA" in the top bar's station label, and the credits in a white box right under it, on the
 * same night sky as the title screen.
 *
 * The text is the team's "Generic cu parteneri.docx" (2026-12-13), in its order: the show and its
 * author, the cast, the four roles, the production lines, and the partners. Everything is centred,
 * in blocks 24dp apart. In a block, a label in the regular reading face ("Regia artistică") sits
 * over the names in Archivo Black, as the Figma frame set the team's names.
 *
 * As on the intro, the box starts just under the bar and is as tall as its text. The credits are
 * longer than a phone screen, so the box stops 20dp above the bottom and they scroll inside it.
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
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))
                    .padding(start = ReadingBoxPadding, end = ReadingBoxPadding, top = 16.dp, bottom = ReadingBoxPadding),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .readingBox()
                        .verticalScroll(rememberScrollState())
                        .padding(ReadingBoxPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    CreditsBlock {
                        CreditsLine(Res.string.credits_show_title, SumarTheme.typography.heading)
                        CreditsLine(Res.string.credits_author, SumarTheme.typography.reading)
                    }
                    NamesBlock(label = Res.string.credits_cast_label, names = cast)
                    roles.forEach { (label, name) -> NamesBlock(label = label, names = listOf(name)) }
                    CreditsBlock {
                        production.forEach { CreditsLine(it, SumarTheme.typography.reading) }
                    }
                    NamesBlock(label = Res.string.credits_partners_label, names = partners)
                }
            }
        }
    }
}

/** A [label] in the reading face over [names] in Archivo Black. */
@Composable
private fun NamesBlock(label: StringResource, names: List<StringResource>) {
    CreditsBlock {
        CreditsLine(label, SumarTheme.typography.reading)
        names.forEach { CreditsLine(it, SumarTheme.typography.body) }
    }
}

/** One centred block of the credits: its lines sit 4dp apart, closer than the blocks. */
@Composable
private fun CreditsBlock(content: @Composable ColumnScope.() -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        content = content,
    )
}

/** One line of the credits, centred even when it wraps (the longest partner's name does). */
@Composable
private fun CreditsLine(text: StringResource, style: TextStyle) {
    Text(
        text = stringResource(text),
        style = style,
        color = SumarTheme.colors.content,
        textAlign = TextAlign.Center,
    )
}

@Preview
@Composable
private fun CreditsScreenPreview() {
    SumarTheme {
        CreditsScreen(onBackClick = {})
    }
}
