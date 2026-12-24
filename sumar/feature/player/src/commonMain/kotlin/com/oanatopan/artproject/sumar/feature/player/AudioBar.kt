package com.oanatopan.artproject.sumar.feature.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.SumarTheme
import com.oanatopan.artproject.design.theme.cd_next
import com.oanatopan.artproject.design.theme.cd_pause
import com.oanatopan.artproject.design.theme.cd_play
import com.oanatopan.artproject.design.theme.cd_previous
import com.oanatopan.artproject.design.theme.ic_player_backward
import com.oanatopan.artproject.design.theme.ic_player_forward
import com.oanatopan.artproject.design.theme.ic_player_pause
import com.oanatopan.artproject.design.theme.ic_player_play
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Figma's ⏮ and ⏭ ("Backward" and "Forward"). */
private val SkipIconSize = DpSize(44.171.dp, 33.69.dp)
/** Figma's ▶ ("Polygon 1"), and the pause that takes its place while playing. */
private val PlayIconSize = DpSize(45.dp, 45.dp)
private val ControlsHeight = 45.dp
private val ControlsSpacing = 10.dp
/** Between the progress line's 20dp strip and the timestamps. */
private val TimestampsSpacing = 10.dp

/**
 * Figma's "Audio Bar & Controls" (restyled 2026-12-13): on black, ⏮ ▶ ⏭ in white across the top,
 * then the progress line, then the elapsed time and the length under its two ends.
 *
 * Only draws: whoever owns the audio passes its state in and acts on the taps (in the app, the
 * journey's `StationAudioBar` with a real player). ⏮ is [onRestartClick], ⏭ is [onSkipClick].
 * While playing, ▶ becomes a pause (not drawn in Figma).
 *
 * The progress line is Figma's progress scrubber ([SeekBar]): dragging the knob or tapping the line
 * calls [onSeek] with the second to jump to. While dragging, the elapsed time follows the finger.
 *
 * 164dp tall, like Figma, or a little more with large text set on the phone, so don't give it a
 * fixed height: the times would be cut off. The 58dp bottom padding is already safe-area-aware in Figma; don't add
 * safeDrawingPadding() on top of it, or the controls get pushed down and clipped.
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
    val onBar = SumarTheme.colors.onAudioBar

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SumarTheme.colors.audioBar)
            .padding(top = 16.dp, bottom = 58.dp, start = 25.dp, end = 25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.height(ControlsHeight),
            horizontalArrangement = Arrangement.spacedBy(ControlsSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PlayerIcon(Res.drawable.ic_player_backward, Res.string.cd_previous, SkipIconSize, onBar, onRestartClick)
            PlayerIcon(
                icon = if (isPlaying) Res.drawable.ic_player_pause else Res.drawable.ic_player_play,
                description = if (isPlaying) Res.string.cd_pause else Res.string.cd_play,
                size = PlayIconSize,
                tint = onBar,
                onClick = onPlayPauseClick,
            )
            PlayerIcon(Res.drawable.ic_player_forward, Res.string.cd_next, SkipIconSize, onBar, onSkipClick)
        }

        SeekBar(
            positionSeconds = positionSeconds,
            durationSeconds = durationSeconds,
            onSeek = onSeek,
            colors = SeekBarDefaults.audioBarColors(),
            onScrub = { scrubSeconds = it },
        )

        Spacer(Modifier.height(TimestampsSpacing))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Timestamp(scrubSeconds ?: positionSeconds, onBar)
            Timestamp(durationSeconds, onBar)
        }
    }
}

/** One of the player's controls: a Figma vector, tinted, tappable. */
@Composable
internal fun PlayerIcon(
    icon: DrawableResource,
    description: StringResource,
    size: DpSize,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Icon(
        painter = painterResource(icon),
        contentDescription = stringResource(description),
        tint = tint,
        modifier = modifier
            .size(size)
            .clickable(role = Role.Button, onClick = onClick),
    )
}

/** How much of the progress line is filled, 0 to 1. */
internal fun progressFraction(positionSeconds: Int, durationSeconds: Int): Float =
    if (durationSeconds > 0) (positionSeconds / durationSeconds.toFloat()).coerceIn(0f, 1f) else 0f

/** m:ss, e.g. 3:45. */
internal fun formatTime(seconds: Int): String = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"

/** [formatTime] in the player's timestamp style. */
@Composable
internal fun Timestamp(seconds: Int, color: Color) {
    Text(
        text = formatTime(seconds),
        style = SumarTheme.typography.timestamp,
        color = color,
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

@Preview
@Composable
private fun AudioBarPlayingPreview() {
    SumarTheme {
        AudioBar(
            isPlaying = true,
            positionSeconds = 146,
            durationSeconds = 225,
            onPlayPauseClick = {},
            onRestartClick = {},
            onSkipClick = {},
            onSeek = {},
        )
    }
}
