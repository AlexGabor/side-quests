package com.oanatopan.artproject.sumar.feature.announcements

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.oanatopan.artproject.design.theme.FontScalePreviews
import com.oanatopan.artproject.design.theme.LabelButton
import com.oanatopan.artproject.design.theme.ReadingBoxPadding
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.ScreenTopBar
import com.oanatopan.artproject.design.theme.SkyBackground
import com.oanatopan.artproject.design.theme.SumarTheme
import com.oanatopan.artproject.design.theme.announcements_title
import com.oanatopan.artproject.design.theme.cd_collapse
import com.oanatopan.artproject.design.theme.cd_expand
import com.oanatopan.artproject.design.theme.labelBox
import com.oanatopan.artproject.design.theme.readingBox
import com.oanatopan.artproject.design.theme.title_credits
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
 * "Anunțuri": recorded announcements. Tapping one opens its player and text under its title.
 * Only one is open at a time and only one can play; [AnnouncementsState] has the rules.
 *
 * On the same night sky as the title screen and the intro: the heading in the top bar's station
 * label, and the list under it. No Figma frame yet.
 *
 * One player serves the whole screen. Leaving the screen releases it, which stops the audio. As in
 * the journey, it pauses while the app is off screen and carries on when the visitor comes back.
 *
 * CREDITS ([onCreditsClick]) stays at the bottom of the screen, under the list (2026-12-19).
 */
@Composable
fun AnnouncementsScreen(
    audioPlayers: AudioPlayerFactory,
    onBackClick: () -> Unit,
    onCreditsClick: () -> Unit,
    announcements: List<Announcement> = AllAnnouncements,
) {
    val player = rememberAudioPlayer(audioPlayers)
    val state = rememberAnnouncementsState(player)
    PauseWhileOffScreen(player)

    val listState = rememberLazyListState()
    // If an announcement opens past the bottom of the screen, scroll just far enough to show all
    // of it once it has finished opening, but never so far that its title leaves the top.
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

    SkyBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        ) {
            ScreenTopBar(title = stringResource(Res.string.announcements_title), onBackClick = onBackClick)
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                // The list ends above CREDITS, and its last item can be scrolled clear of it.
                contentPadding = PaddingValues(
                    start = ReadingBoxPadding,
                    end = ReadingBoxPadding,
                    top = 16.dp,
                    bottom = 16.dp,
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
            // Same label as the title screen's CREDITS, 58dp from the bottom like the intro's
            // button (already clear of the navigation bar).
            LabelButton(
                text = stringResource(Res.string.title_credits),
                onClick = onCreditsClick,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(start = ReadingBoxPadding, end = ReadingBoxPadding, top = 8.dp, bottom = 58.dp),
            )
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
 * One announcement: its title in a station label, like the buttons, since tapping it opens
 * it. It opens onto a white box, like the intro's, holding the player and the text under it. The
 * player comes first so play/pause stays next to where the visitor tapped, however long the text
 * is.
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
    val chevronTurn by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(ExpandMillis),
    )
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .labelBox()
                .clickable(
                    onClickLabel = stringResource(if (expanded) Res.string.cd_collapse else Res.string.cd_expand),
                    onClick = onClick,
                )
                .padding(start = 20.dp, end = 16.dp, top = 14.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = announcement.title,
                style = SumarTheme.typography.body,
                color = SumarTheme.colors.onLabel,
                modifier = Modifier.weight(1f),
            )
            Icon(
                imageVector = Icons.Filled.ExpandMore,
                contentDescription = null,
                tint = SumarTheme.colors.onLabel,
                modifier = Modifier.rotate(chevronTurn),
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(animationSpec = tween(ExpandMillis)) + fadeIn(animationSpec = tween(ExpandMillis)),
            exit = shrinkVertically(animationSpec = tween(ExpandMillis)) + fadeOut(animationSpec = tween(ExpandMillis)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .readingBox()
                    .padding(top = 12.dp, bottom = ReadingBoxPadding),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AnnouncementPlayer(
                    player = player,
                    track = announcement.audio,
                    onPlayPauseClick = onPlayPauseClick,
                    modifier = Modifier.padding(start = 4.dp, end = ReadingBoxPadding),
                )
                // One Text per paragraph, 16dp apart, like the intro's.
                Column(
                    modifier = Modifier.padding(horizontal = ReadingBoxPadding),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    announcement.text.lines().forEach { paragraph ->
                        Text(
                            text = paragraph,
                            style = SumarTheme.typography.reading,
                            color = SumarTheme.colors.content,
                        )
                    }
                }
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

@FontScalePreviews
@Composable
private fun AnnouncementsScreenPreview() {
    SumarTheme {
        AnnouncementsScreen(audioPlayers = PreviewAudioPlayer.Factory, onBackClick = {}, onCreditsClick = {})
    }
}

@Preview
@Composable
private fun OpenAnnouncementPreview() {
    val announcement = AllAnnouncements.first()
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
