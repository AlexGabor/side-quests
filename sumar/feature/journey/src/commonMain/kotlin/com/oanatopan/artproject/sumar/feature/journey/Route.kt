package com.oanatopan.artproject.sumar.feature.journey

import androidx.compose.ui.geometry.Offset
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.station_photo_1
import com.oanatopan.artproject.design.theme.station_title_1
import com.oanatopan.artproject.design.theme.station_title_2
import com.oanatopan.artproject.design.theme.station_title_3
import com.oanatopan.artproject.design.theme.station_title_4
import com.oanatopan.artproject.design.theme.station_title_5
import com.oanatopan.artproject.design.theme.station_title_6
import com.oanatopan.artproject.design.theme.station_title_7
import com.oanatopan.artproject.sumar.audio.AudioTrack
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import kotlin.math.roundToInt

/**
 * Map size in map units: 1 unit = 1dp at zoom 1, equal to the pixels of the 1x art export.
 * A sharper export can replace the drawable without changing anything here.
 */
internal const val MapWidth = 2008f
internal const val MapHeight = 1420f

/**
 * A stop on the route. [position] is the centre of its ring in the art, in map units; [audio] is
 * the recording played there; [photo] fills the box at the bottom right of the ring (empty when
 * null).
 */
internal class Station(
    val title: StringResource,
    val position: Offset,
    val audio: AudioTrack,
    val photo: DrawableResource? = null,
)

/** In route order. Every hop to the next station is a straight segment of the dotted track. */
internal val route = listOf(
    Station(Res.string.station_title_1, Offset(261f, 603f), AudioTrack.Station1, Res.drawable.station_photo_1),
    Station(Res.string.station_title_2, Offset(642f, 611f), AudioTrack.Station2),
    Station(Res.string.station_title_3, Offset(870f, 680f), AudioTrack.Station3),
    Station(Res.string.station_title_4, Offset(1090f, 859f), AudioTrack.Station4),
    Station(Res.string.station_title_5, Offset(1336f, 714f), AudioTrack.Station5),
    Station(Res.string.station_title_6, Offset(1521f, 684f), AudioTrack.Station6),
    Station(Res.string.station_title_7, Offset(1657f, 362f), AudioTrack.Station7),
)

/** Longer hops take longer: 1.8–4s (S5→S6 ≈ 2.3s, S1→S2 ≈ 3.5s). */
internal fun rideDurationMillis(from: Int): Int {
    val distance = (route[from + 1].position - route[from].position).getDistance()
    return (1200 + distance * 6).roundToInt().coerceIn(1800, 4000)
}
