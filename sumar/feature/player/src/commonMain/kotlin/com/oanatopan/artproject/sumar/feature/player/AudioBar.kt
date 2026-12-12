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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
 * The progress line has a knob ([SeekBar], not in Figma): dragging it or tapping the line calls
 * [onSeek] with the second to jump to. While dragging, the elapsed time follows the finger.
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
    onSeek: (seconds: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    // The second under the finger while the knob is dragged, otherwise null.
    var scrubSeconds by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SumarTheme.colors.playerBarBackground)
            // Figma: 16dp above the line and 8dp below it. The seek bar's touch strip reaches
            // 10dp above and below its 4dp line, so 6dp + strip keeps the line where Figma has it
            // (the controls sit 2dp lower than in Figma).
            .padding(top = 6.dp, bottom = 58.dp, start = 25.dp, end = 25.dp),
    ) {
        SeekBar(
            positionSeconds = positionSeconds,
            durationSeconds = durationSeconds,
            onSeek = onSeek,
            onScrub = { scrubSeconds = it },
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Timestamp(scrubSeconds ?: positionSeconds)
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
internal fun formatTime(seconds: Int): String = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"

/** [formatTime] in the player's timestamp style. */
@Composable
internal fun Timestamp(seconds: Int) {
    Text(
        text = formatTime(seconds),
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
            onSeek = {},
        )
    }
}
