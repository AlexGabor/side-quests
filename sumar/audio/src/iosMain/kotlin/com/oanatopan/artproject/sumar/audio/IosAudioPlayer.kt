package com.oanatopan.artproject.sumar.audio

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.jetbrains.compose.resources.ExperimentalResourceApi
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioPlayerDelegateProtocol
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.Foundation.NSError
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.darwin.NSObject

/**
 * [AudioPlayer] on AVAudioPlayer. It reads the file straight from the app bundle, knows the exact
 * length up front and seeks precisely: all that short bundled recordings need.
 *
 * The audio session uses the `playback` category, so the guide is heard even with the ring/silent
 * switch set to silent. Info.plist has no background-audio mode: when the app leaves the screen,
 * the journey pauses playback (see `StationAudioBar`).
 */
@OptIn(ExperimentalForeignApi::class, ExperimentalResourceApi::class)
class IosAudioPlayer : AudioPlayer {
    private val scope = MainScope()
    private val ticker = PositionTicker(scope, ::publish)
    private var track: AudioTrack? = null
    private var player: AVAudioPlayer? = null
    private var status = PlaybackStatus.Idle
    private val mutableState = MutableStateFlow(PlaybackState())
    override val state: StateFlow<PlaybackState> = mutableState.asStateFlow()

    // AVAudioPlayer only holds its delegate weakly, so this player keeps it alive.
    private val events = object : NSObject(), AVAudioPlayerDelegateProtocol {
        override fun audioPlayerDidFinishPlaying(player: AVAudioPlayer, successfully: Boolean) {
            status = if (successfully) PlaybackStatus.Ended else PlaybackStatus.Error
            publish()
        }

        override fun audioPlayerDecodeErrorDidOccur(player: AVAudioPlayer, error: NSError?) {
            status = PlaybackStatus.Error
            publish()
        }
    }

    init {
        AVAudioSession.sharedInstance().setCategory(AVAudioSessionCategoryPlayback, error = null)
    }

    override fun load(track: AudioTrack, startAtMillis: Long) {
        closeCurrent()
        this.track = track
        player = open(track)?.apply {
            delegate = events
            prepareToPlay()
            currentTime = startAtMillis.coerceAtLeast(0) / 1000.0
        }
        status = if (player != null) PlaybackStatus.Ready else PlaybackStatus.Error
        publish()
    }

    override fun play() {
        val player = player ?: return
        if (status == PlaybackStatus.Ended) player.currentTime = 0.0
        status = PlaybackStatus.Ready
        player.play()
        publish()
    }

    override fun pause() {
        player?.pause()
        publish()
    }

    override fun seekTo(millis: Long) {
        val player = player ?: return
        player.currentTime = millis.coerceIn(0, player.durationMillis) / 1000.0
        if (status == PlaybackStatus.Ended) status = PlaybackStatus.Ready
        publish()
    }

    override fun release() {
        scope.cancel()
        closeCurrent()
    }

    /** The bundled file, or null if it's missing or AVAudioPlayer can't open it. */
    private fun open(track: AudioTrack): AVAudioPlayer? {
        val url = NSURL.URLWithString(Res.getUri(track.resourcePath)) ?: return null
        val path = url.path ?: return null
        if (!NSFileManager.defaultManager.fileExistsAtPath(path)) return null
        return runCatching { AVAudioPlayer(contentsOfURL = url, error = null) }.getOrNull()
    }

    private fun closeCurrent() {
        player?.run {
            stop()
            delegate = null
        }
        player = null
    }

    private fun publish() {
        val player = player
        val isPlaying = player?.playing == true
        mutableState.value = PlaybackState(
            track = track,
            status = status,
            isPlaying = isPlaying,
            positionMillis = when {
                player == null -> 0
                // AVAudioPlayer may rewind once it finishes; the progress line should stay full.
                status == PlaybackStatus.Ended -> player.durationMillis
                else -> (player.currentTime * 1000).toLong()
            },
            durationMillis = player?.durationMillis ?: 0,
        )
        ticker.update(isPlaying)
    }

    private val AVAudioPlayer.durationMillis: Long get() = (duration * 1000).toLong()
}
