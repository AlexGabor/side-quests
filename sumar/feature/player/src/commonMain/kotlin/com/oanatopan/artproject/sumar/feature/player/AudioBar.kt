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
import org.jetbrains.compose.resources.stringResource

/**
 * Figma's "Audio Bar & Controls": progress line, timestamps, and prev/play-pause/next.
 *
 * Only draws: whoever owns the audio passes its state in and acts on the taps (in the app, the
 * journey's `StationAudioBar` with a real player). ⏮ is [onRestartClick], ⏭ is [onSkipClick].
 *
 * The 58dp bottom padding is already safe-area-aware in Figma; don't add safeDrawingPadding() on
 * top of it, or the controls get pushed down and clipped.
 */
@Composable
fun AudioBar(
    isPlaying: Boolean,
    positionSeconds: Int,
    durationSeconds: Int,
    onPlayPauseClick: () -> Unit,
    onRestartClick: () -> Unit,
    onSkipClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SumarTheme.colors.playerBarBackground)
            .padding(top = 16.dp, bottom = 58.dp, start = 25.dp, end = 25.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LinearProgressIndicator(
            progress = { progressFraction(positionSeconds, durationSeconds) },
            modifier = Modifier.fillMaxWidth(),
            color = SumarTheme.colors.secondaryAction,
            trackColor = Color.White, // Figma's unfilled track is plain white.
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Timestamp(positionSeconds)
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.SkipPrevious,
                    contentDescription = stringResource(Res.string.cd_previous),
                    tint = SumarTheme.colors.secondaryAction,
                    modifier = Modifier.size(32.dp).clickable(onClick = onRestartClick),
                )
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = stringResource(if (isPlaying) Res.string.cd_pause else Res.string.cd_play),
                    tint = SumarTheme.colors.secondaryAction,
                    modifier = Modifier.size(40.dp).clickable(onClick = onPlayPauseClick),
                )
                Icon(
                    imageVector = Icons.Filled.SkipNext,
                    contentDescription = stringResource(Res.string.cd_next),
                    tint = SumarTheme.colors.secondaryAction,
                    modifier = Modifier.size(32.dp).clickable(onClick = onSkipClick),
                )
            }
            Timestamp(durationSeconds)
        }
    }
}

/** How much of the progress line is filled, 0 to 1. */
internal fun progressFraction(positionSeconds: Int, durationSeconds: Int): Float =
    if (durationSeconds > 0) (positionSeconds / durationSeconds.toFloat()).coerceIn(0f, 1f) else 0f

/** m:ss, e.g. 3:45. */
@Composable
internal fun Timestamp(seconds: Int) {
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
        AudioBar(
            isPlaying = false,
            positionSeconds = 84,
            durationSeconds = 225,
            onPlayPauseClick = {},
            onRestartClick = {},
            onSkipClick = {},
        )
    }
}
