package com.oanatopan.artproject.sumar.feature.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.SumarTheme
import com.oanatopan.artproject.design.theme.cd_pause
import com.oanatopan.artproject.design.theme.cd_play
import org.jetbrains.compose.resources.stringResource

/**
 * A small player to sit inside a list item: play/pause, then the progress line with the elapsed
 * time and the length under it. Same colours and parts as [AudioBar], without ⏮/⏭ and without
 * the padding [AudioBar] keeps for the bottom edge of the screen. Not in Figma.
 *
 * Only draws, like [AudioBar]: whoever owns the audio passes its state in and acts on the taps.
 * The progress line has the same draggable knob as [AudioBar] ([SeekBar] → [onSeek]). Its unfilled
 * part is white like [AudioBar]'s; pass a [trackColor] that shows on whatever is behind it.
 */
@Composable
fun CompactAudioPlayer(
    isPlaying: Boolean,
    positionSeconds: Int,
    durationSeconds: Int,
    onPlayPauseClick: () -> Unit,
    onSeek: (seconds: Int) -> Unit,
    modifier: Modifier = Modifier,
    trackColor: Color = Color.White,
) {
    // The second under the finger while the knob is dragged, otherwise null.
    var scrubSeconds by remember { mutableStateOf<Int?>(null) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
            contentDescription = stringResource(if (isPlaying) Res.string.cd_pause else Res.string.cd_play),
            tint = SumarTheme.colors.secondaryAction,
            // 48dp to tap, with a round ripple around the 40dp icon.
            modifier = Modifier
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onPlayPauseClick)
                .padding(4.dp)
                .size(40.dp),
        )
        // No spacing under the seek bar: its touch strip already leaves 10dp below the line.
        Column(modifier = Modifier.weight(1f)) {
            SeekBar(
                positionSeconds = positionSeconds,
                durationSeconds = durationSeconds,
                onSeek = onSeek,
                onScrub = { scrubSeconds = it },
                trackColor = trackColor,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Timestamp(scrubSeconds ?: positionSeconds)
                Timestamp(durationSeconds)
            }
        }
    }
}

@Preview
@Composable
private fun CompactAudioPlayerPreview() {
    SumarTheme {
        CompactAudioPlayer(
            isPlaying = true,
            positionSeconds = 12,
            durationSeconds = 30,
            onPlayPauseClick = {},
            onSeek = {},
            modifier = Modifier.background(SumarTheme.colors.playerBarBackground).padding(8.dp),
        )
    }
}
