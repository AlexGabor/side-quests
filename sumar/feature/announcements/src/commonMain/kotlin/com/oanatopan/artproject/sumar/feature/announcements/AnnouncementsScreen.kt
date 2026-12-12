package com.oanatopan.artproject.sumar.feature.announcements

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.oanatopan.artproject.design.theme.BackButton
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.SumarTheme
import com.oanatopan.artproject.design.theme.announcements_title
import com.oanatopan.artproject.design.theme.cd_collapse
import com.oanatopan.artproject.design.theme.cd_expand
import com.oanatopan.artproject.sumar.audio.AudioPlayer
import com.oanatopan.artproject.sumar.audio.AudioPlayerFactory
import com.oanatopan.artproject.sumar.audio.AudioTrack
import com.oanatopan.artproject.sumar.audio.PreviewAudioPlayer
import com.oanatopan.artproject.sumar.audio.rememberAudioPlayer
import com.oanatopan.artproject.sumar.feature.player.CompactAudioPlayer
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

/** How long an announcement takes to open or close. */
private const val ExpandMillis = 250

/**
 * "Anunțuri": recorded announcements, newest first. Tapping one opens its player and text under
 * its date and time. Only one is open at a time and only one can play; [AnnouncementsState] has
 * the rules.
 *
 * Laid out like the intro: cream, the back chevron, the heading under it. No Figma frame yet.
 *
 * One player serves the whole screen. Leaving the screen releases it, which stops the audio. As in
 * the journey, it pauses while the app is off screen and carries on when the visitor comes back.
 */
@Composable
fun AnnouncementsScreen(
    audioPlayers: AudioPlayerFactory,
    onBackClick: () -> Unit,
    announcements: List<Announcement> = FakeAnnouncements,
) {
    val player = rememberAudioPlayer(audioPlayers)
    val state = rememberAnnouncementsState(player)
    PauseWhileOffScreen(player)

    val listState = rememberLazyListState()
    // If an announcement opens past the bottom of the screen, scroll just far enough to show all
    // of it once it has finished opening, but never so far that its date leaves the top.
    LaunchedEffect(state.expandedId) {
        val index = announcements.indexOfFirst { it.id == state.expandedId }
        if (index < 0) return@LaunchedEffect
        delay(ExpandMillis.toLong())
        val layout = listState.layoutInfo
        val item = layout.visibleItemsInfo.firstOrNull { it.index == index } ?: return@LaunchedEffect
        val hiddenBelow = item.offset + item.size - (layout.viewportEndOffset - layout.afterContentPadding)
        val scroll = minOf(hiddenBelow, item.offset)
        if (scroll > 0) listState.animateScrollBy(scroll.toFloat())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SumarTheme.colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
    ) {
        BackButton(onClick = onBackClick, modifier = Modifier.padding(start = 8.dp, top = 4.dp))
        Text(
            text = stringResource(Res.string.announcements_title),
            style = SumarTheme.typography.heading,
            color = SumarTheme.colors.heading,
            modifier = Modifier.padding(horizontal = 25.dp, vertical = 8.dp),
        )
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            // The list scrolls under the navigation bar, and its last item can still be scrolled clear of it.
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 8.dp,
                bottom = 24.dp + WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom).asPaddingValues().calculateBottomPadding(),
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(announcements, key = { it.id }) { announcement ->
                AnnouncementItem(
                    announcement = announcement,
                    expanded = announcement.id == state.expandedId,
                    player = player,
                    onClick = { state.onItemClick(announcement) },
                    onPlayPauseClick = { state.onPlayPauseClick(announcement) },
                )
            }
        }
    }
}

/** Pauses [player] when the app leaves the screen, and plays on when it returns if it was playing. */
@Composable
private fun PauseWhileOffScreen(player: AudioPlayer) {
    var resumeOnReturn by remember { mutableStateOf(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        resumeOnReturn = player.state.value.isPlaying
        player.pause()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        if (resumeOnReturn) player.play()
        resumeOnReturn = false
    }
}

/**
 * One announcement: a teal bar with its date and time, like the title screen's teal buttons. It
 * opens onto a cream panel holding the player, in the Audio Bar's colours, and the text under it.
 * The player comes first so play/pause stays next to where the visitor tapped, however long the
 * text is.
 */
@Composable
private fun AnnouncementItem(
    announcement: Announcement,
    expanded: Boolean,
    player: AudioPlayer,
    onClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    val chevronTurn by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(ExpandMillis),
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(2.dp, SumarTheme.colors.secondaryAction, shape)
            .background(SumarTheme.colors.playerBarBackground),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SumarTheme.colors.secondaryAction)
                .clickable(
                    onClickLabel = stringResource(if (expanded) Res.string.cd_collapse else Res.string.cd_expand),
                    onClick = onClick,
                )
                .padding(start = 20.dp, end = 16.dp, top = 14.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = announcement.dateTime,
                style = SumarTheme.typography.body,
                color = SumarTheme.colors.onAction,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = SumarTheme.colors.onAction,
                modifier = Modifier.rotate(chevronTurn),
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(animationSpec = tween(ExpandMillis)) + fadeIn(animationSpec = tween(ExpandMillis)),
            exit = shrinkVertically(animationSpec = tween(ExpandMillis)) + fadeOut(animationSpec = tween(ExpandMillis)),
        ) {
            Column(
                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AnnouncementPlayer(
                    player = player,
                    track = announcement.audio,
                    onPlayPauseClick = onPlayPauseClick,
                    modifier = Modifier.padding(start = 4.dp, end = 20.dp),
                )
                Text(
                    text = announcement.text,
                    style = SumarTheme.typography.reading,
                    color = SumarTheme.colors.content,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
        }
    }
}

/** The open announcement's player, showing [track]'s progress on [player]. */
@Composable
private fun AnnouncementPlayer(
    player: AudioPlayer,
    track: AudioTrack,
    onPlayPauseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by player.state.collectAsState()
    // Only this track's updates: the player may still describe the previous one for a moment.
    val current = state.takeIf { it.track == track }
    CompactAudioPlayer(
        isPlaying = current?.isPlaying == true,
        positionSeconds = current?.let { (it.positionMillis / 1000).toInt() } ?: 0,
        durationSeconds = current?.let { (it.durationMillis / 1000).toInt() } ?: 0,
        onPlayPauseClick = onPlayPauseClick,
        // Only reachable once this track is loaded: until then its length is 0 and the knob is inert.
        onSeek = { seconds -> player.seekTo(seconds * 1000L) },
        modifier = modifier,
    )
}

@Preview
@Composable
private fun AnnouncementsScreenPreview() {
    SumarTheme {
        AnnouncementsScreen(audioPlayers = PreviewAudioPlayer.Factory, onBackClick = {})
    }
}

@Preview
@Composable
private fun OpenAnnouncementPreview() {
    val announcement = FakeAnnouncements.first()
    val player = remember { PreviewAudioPlayer().apply { load(announcement.audio, startAtMillis = 84_000) } }
    SumarTheme {
        AnnouncementItem(
            announcement = announcement,
            expanded = true,
            player = player,
            onClick = {},
            onPlayPauseClick = { if (player.state.value.isPlaying) player.pause() else player.play() },
        )
    }
}
