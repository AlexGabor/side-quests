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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.SumarTheme
import com.oanatopan.artproject.design.theme.cd_pause
import com.oanatopan.artproject.design.theme.cd_play
import com.oanatopan.artproject.design.theme.ic_player_pause
import com.oanatopan.artproject.design.theme.ic_player_play
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * A small player to sit inside a list item: play/pause, then the progress line with the elapsed
 * time and the length under it. Not in Figma as a whole: it's the Audio Bar's play/pause shapes and
 * Figma's progress scrubber ("audio-progress-bar") in the scrubber's own light colours, for a white
 * box (an open announcement). No ⏮/⏭, and none of the padding [AudioBar] keeps for the bottom edge
 * of the screen.
 *
 * Only draws, like [AudioBar]: whoever owns the audio passes its state in and acts on the taps.
 * The progress line has the same draggable knob as [AudioBar] ([SeekBar] → [onSeek]). As in Figma,
 * both times are grey; the elapsed one turns dark while the knob is dragged.
 */
@Composable
fun CompactAudioPlayer(
    isPlaying: Boolean,
    positionSeconds: Int,
    durationSeconds: Int,
    onPlayPauseClick: () -> Unit,
    onSeek: (seconds: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    // The second under the finger while the knob is dragged, otherwise null.
    var scrubSeconds by remember { mutableStateOf<Int?>(null) }
    val colors = SumarTheme.colors

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(if (isPlaying) Res.drawable.ic_player_pause else Res.drawable.ic_player_play),
            contentDescription = stringResource(if (isPlaying) Res.string.cd_pause else Res.string.cd_play),
            tint = colors.scrubberInk,
            // 48dp to tap, with a round ripple around the 40dp icon.
            modifier = Modifier
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onPlayPauseClick)
                .padding(4.dp)
                .size(40.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            SeekBar(
                positionSeconds = positionSeconds,
                durationSeconds = durationSeconds,
                onSeek = onSeek,
                colors = SeekBarDefaults.lightColors(),
                onScrub = { scrubSeconds = it },
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Timestamp(
                    seconds = scrubSeconds ?: positionSeconds,
                    color = if (scrubSeconds != null) colors.scrubberInk else colors.scrubberMuted,
                )
                Timestamp(durationSeconds, colors.scrubberMuted)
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
            modifier = Modifier.background(SumarTheme.colors.readingBox).padding(8.dp),
        )
    }
}
