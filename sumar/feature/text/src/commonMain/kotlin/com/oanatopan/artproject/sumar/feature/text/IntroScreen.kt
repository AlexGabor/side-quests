package com.oanatopan.artproject.sumar.feature.text

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.oanatopan.artproject.design.theme.BackButton
import com.oanatopan.artproject.design.theme.PrimaryButton
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.SumarTheme
import com.oanatopan.artproject.design.theme.intro_body_1
import com.oanatopan.artproject.design.theme.intro_body_2
import com.oanatopan.artproject.design.theme.intro_body_3
import com.oanatopan.artproject.design.theme.intro_body_4
import com.oanatopan.artproject.design.theme.intro_continue
import com.oanatopan.artproject.design.theme.intro_title
import org.jetbrains.compose.resources.stringResource

private val paragraphs = listOf(Res.string.intro_body_1, Res.string.intro_body_2, Res.string.intro_body_3, Res.string.intro_body_4)

/**
 * The text page between START and Stație 1: laid out like Credits (cream, back chevron, content
 * right under it), with "Începe traseul" pinned at the bottom.
 */
@Composable
fun IntroScreen(
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().background(SumarTheme.colors.background)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                .verticalScroll(rememberScrollState()),
        ) {
            BackButton(onClick = onBackClick, modifier = Modifier.padding(start = 8.dp, top = 4.dp))
            Column(
                modifier = Modifier.padding(horizontal = 25.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = stringResource(Res.string.intro_title),
                    style = SumarTheme.typography.heading,
                    color = SumarTheme.colors.heading,
                )
                paragraphs.forEach {
                    Text(
                        text = stringResource(it),
                        style = SumarTheme.typography.reading,
                        color = SumarTheme.colors.content,
                    )
                }
            }
        }

        PrimaryButton(
            text = stringResource(Res.string.intro_continue),
            onClick = onContinueClick,
            modifier = Modifier.padding(start = 25.dp, end = 25.dp, top = 16.dp, bottom = 58.dp),
        )
    }
}

@Preview
@Composable
private fun IntroScreenPreview() {
    SumarTheme {
        IntroScreen(onBackClick = {}, onContinueClick = {})
    }
}
