package com.oanatopan.artproject.sumar.feature.journey

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import com.oanatopan.artproject.design.theme.Res
import com.oanatopan.artproject.design.theme.station_name_1
import com.oanatopan.artproject.design.theme.station_name_2
import com.oanatopan.artproject.design.theme.station_name_3
import com.oanatopan.artproject.design.theme.station_name_4
import com.oanatopan.artproject.design.theme.station_name_5
import com.oanatopan.artproject.design.theme.station_name_6
import com.oanatopan.artproject.design.theme.station_name_7
// Hidden for now (Oana, 2026-12-13): the placeholder rabbit, until the real toys arrive.
// import com.oanatopan.artproject.design.theme.station_photo_1
import com.oanatopan.artproject.design.theme.station_tag_1
import com.oanatopan.artproject.design.theme.station_tag_2
import com.oanatopan.artproject.design.theme.station_tag_3
import com.oanatopan.artproject.design.theme.station_tag_4
import com.oanatopan.artproject.design.theme.station_tag_5
import com.oanatopan.artproject.design.theme.station_tag_6
import com.oanatopan.artproject.design.theme.station_tag_7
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
 * Map size in map units: 1 unit = 1dp at zoom 1. The art (`mama_noastra_HARTA`, 4500 px square,
 * 2026-12-13) has 5 px for every 3 units. The scale keeps a station ring's outer radius at 22
 * units, the same size on screen as on the earlier map. The drawable is scaled by its actual
 * width, so a sharper export of the same art can replace it without changing anything here.
 */
internal const val MapWidth = 2700f
internal const val MapHeight = 2700f

/**
 * A stop on the route. [position] is the centre of its ring in the art, in map units. [title] is
 * "Stație N" (the title screen's "Ultima oprire"). [tag] is the station's name tag from the
 * designer (CRISTINA, MARIA, …), shown in the journey's top bar, and [name] is the same name for
 * screen readers. [audio] is the recording played there.
 *
 * [toy] is the station's toy: a cut-out with a transparent background, drawn free on the sky with
 * no frame, at the bottom right of the ring. It appears as the story starts and goes into the
 * backpack once the story ends (`Luggage.kt`). Null draws nothing, though the animations still run
 * with their timing; no station has its real toy yet.
 */
internal class Station(
    val title: StringResource,
    val name: StringResource,
    val tag: DrawableResource,
    val position: Offset,
    val audio: AudioTrack,
    val toy: DrawableResource? = null,
)

/**
 * The map's nine rings are numbered 0–8 along the track. Rings 1–7 are the stations, in route
 * order. Ring 0 is where the metro comes in from when the journey starts ([MetroEntry]); ring 8 is
 * where it leaves to alone at the end, after Stație 7 ([MetroExit]). Neither has a screen of its
 * own. Every hop to the next ring is a straight segment of the solid track.
 */
internal val route = listOf(
    Station(
        Res.string.station_title_1, Res.string.station_name_1, Res.drawable.station_tag_1,
        Offset(619f, 1291f), AudioTrack.Station1,
        // Hidden for now (Oana, 2026-12-13): the placeholder rabbit, until the real toys arrive.
        // Uncommented, it shows with no frame and runs the toy's animations.
        // toy = Res.drawable.station_photo_1,
    ),
    Station(
        Res.string.station_title_2, Res.string.station_name_2, Res.drawable.station_tag_2,
        Offset(994f, 1298f), AudioTrack.Station2,
    ),
    Station(
        Res.string.station_title_3, Res.string.station_name_3, Res.drawable.station_tag_3,
        Offset(1217f, 1367f), AudioTrack.Station3,
    ),
    Station(
        Res.string.station_title_4, Res.string.station_name_4, Res.drawable.station_tag_4,
        Offset(1433f, 1542f), AudioTrack.Station4,
    ),
    Station(
        Res.string.station_title_5, Res.string.station_name_5, Res.drawable.station_tag_5,
        Offset(1675f, 1400f), AudioTrack.Station5,
    ),
    Station(
        Res.string.station_title_6, Res.string.station_name_6, Res.drawable.station_tag_6,
        Offset(1857f, 1370f), AudioTrack.Station6,
    ),
    Station(
        Res.string.station_title_7, Res.string.station_name_7, Res.drawable.station_tag_7,
        Offset(1990f, 1054f), AudioTrack.Station7,
    ),
)

/** Ring 0, in map units: off screen to the left of Stație 1, where the metro comes in from. */
internal val MetroEntry = Offset(183f, 1336f)

/**
 * Ring 8, in map units: off screen up and to the right of Stație 7, where the metro leaves to alone
 * at the end of the journey, leaving the backpack behind.
 */
internal val MetroExit = Offset(2371f, 754f)

/**
 * The point on the track at [position], counted in stations: 0 is Stație 1, 2.5 is halfway from
 * Stație 3 to Stație 4, and −1 is ring 0 ([MetroEntry]), so −0.5 is halfway from it to Stație 1.
 * Past the last station it carries on to ring 8 ([MetroExit]): 7 is ring 8, 6.5 halfway there.
 */
internal fun trackPoint(position: Float): Offset {
    if (position < 0f) return lerp(MetroEntry, route[0].position, (position + 1f).coerceIn(0f, 1f))
    if (position >= route.lastIndex) {
        return lerp(route.last().position, MetroExit, (position - route.lastIndex).coerceIn(0f, 1f))
    }
    val passed = position.toInt()
    return lerp(route[passed].position, route[passed + 1].position, position - passed)
}

/** Longer hops take longer: 1.8–4s (S5→S6 ≈ 2.3s, S6→S7 ≈ 3.3s). */
internal fun rideDurationMillis(from: Int): Int = hopDurationMillis(route[from + 1].position - route[from].position)

/** The metro's way in from ring 0 to Stație 1, timed like a ride (≈ 3.8s). */
internal fun entranceDurationMillis(): Int = hopDurationMillis(route[0].position - MetroEntry)

/** The metro's way out from Stație 7 to ring 8, at the end, timed like a ride (4s). */
internal fun exitDurationMillis(): Int = hopDurationMillis(MetroExit - route.last().position)

private fun hopDurationMillis(hop: Offset): Int = (1200 + hop.getDistance() * 6).roundToInt().coerceIn(1800, 4000)
