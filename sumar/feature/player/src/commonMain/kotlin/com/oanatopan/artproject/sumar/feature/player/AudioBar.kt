package com.oanatopan.artproject.sumar.feature.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.SumarTheme
import com.oanatopan.artproject.design.theme.cd_next
import com.oanatopan.artproject.design.theme.cd_pause
import com.oanatopan.artproject.design.theme.cd_play
import com.oanatopan.artproject.design.theme.cd_previous
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

/**
 * Figma's "Audio Bar & Controls": progress line, timestamps, and prev/play-pause/next.
 *
 * There's no real audio yet, so play runs a placeholder clock: ⏮ restarts, ⏭ jumps to the end,
 * and reaching the end calls [onCompleted].
 *
 * The 58dp bottom padding is already safe-area-aware in Figma; don't add safeDrawingPadding() on
 * top of it, or the controls get pushed down and clipped.
 */
@Composable
fun AudioBar(
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier,
    durationSeconds: Int = 225,
) {
    var isPlaying by remember { mutableStateOf(false) }
    var position by remember { mutableIntStateOf(0) }

    fun finish() {
        position = durationSeconds
        isPlaying = false
        onCompleted()
    }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            delay(1000)
            if (++position >= durationSeconds) finish()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SumarTheme.colors.playerBarBackground)
            .padding(top = 16.dp, bottom = 58.dp, start = 25.dp, end = 25.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LinearProgressIndicator(
            progress = { position / durationSeconds.toFloat() },
            modifier = Modifier.fillMaxWidth(),
            color = SumarTheme.colors.secondaryAction,
            trackColor = Color.White, // Figma's unfilled track is plain white.
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Timestamp(position)
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.SkipPrevious,
                    contentDescription = stringResource(Res.string.cd_previous),
                    tint = SumarTheme.colors.secondaryAction,
                    modifier = Modifier.size(32.dp).clickable { position = 0 },
                )
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = stringResource(if (isPlaying) Res.string.cd_pause else Res.string.cd_play),
                    tint = SumarTheme.colors.secondaryAction,
                    modifier = Modifier.size(40.dp).clickable {
                        if (position >= durationSeconds) position = 0
                        isPlaying = !isPlaying
                    },
                )
                Icon(
                    imageVector = Icons.Filled.SkipNext,
                    contentDescription = stringResource(Res.string.cd_next),
                    tint = SumarTheme.colors.secondaryAction,
                    modifier = Modifier.size(32.dp).clickable { finish() },
                )
            }
            Timestamp(durationSeconds)
        }
    }
}

/** m:ss, e.g. 3:45. */
@Composable
private fun Timestamp(seconds: Int) {
    Text(
        text = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}",
        style = SumarTheme.typography.timestamp,
        color = SumarTheme.colors.secondaryAction,
    )
}

@Preview
@Composable
private fun AudioBarPreview() {
    SumarTheme {
        AudioBar(onCompleted = {})
    }
}
