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
import com.oanatopan.artproject.design.theme.station_tag_1
import com.oanatopan.artproject.design.theme.station_tag_2
import com.oanatopan.artproject.design.theme.station_tag_3
import com.oanatopan.artproject.design.theme.station_tag_4
import com.oanatopan.artproject.design.theme.station_tag_5
import com.oanatopan.artproject.design.theme.station_tag_6
import com.oanatopan.artproject.design.theme.station_tag_7
import com.oanatopan.artproject.design.theme.toy_1
import com.oanatopan.artproject.design.theme.toy_2
import com.oanatopan.artproject.design.theme.toy_3
import com.oanatopan.artproject.design.theme.toy_4
import com.oanatopan.artproject.design.theme.toy_5
import com.oanatopan.artproject.design.theme.toy_6
import com.oanatopan.artproject.design.theme.toy_7
import com.oanatopan.artproject.sumar.audio.AudioTrack
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

/**
 * Map size in map units: 1 unit = 1dp at zoom 1. The art (`mama_noastra_HARTA`, 4500 px square,
 * 2026-12-13) has 5 px for every 3 units. The scale keeps a station ring's outer radius at 22
 * units, the same size on screen as on the earlier map. The drawable is scaled by its actual
 * width, so a sharper export of the same art can replace it without changing anything here.
 */
internal const val MapWidth = 2700f
internal const val MapHeight = 2700f

/**
 * A stop on the route. [position] is the centre of its ring in the art, in map units. [tag] is the station's name tag from the
 * designer (CRISTINA, MARIA, …), shown over its ring on the journey, and [name] is the same name for
 * screen readers and for the title screen ("Ați rămas la stația: Olivia"). [audio] is the recording played there.
 *
 * [toy] is the station's toy (`myairbridge-Jucarii`, 2026-12-19: `0N_….png` is Stație N's): a
 * cut-out with a transparent background, drawn free on the sky with no frame, at the bottom left of
 * the ring. It appears once the camera has zoomed in and the name tag has popped up, and goes onto
 * the backpack when the visitor moves on (`Luggage.kt`).
 */
internal class Station(
    val name: StringResource,
    val tag: DrawableResource,
    val position: Offset,
    val audio: AudioTrack,
    val toy: DrawableResource,
)

/**
 * The map's nine rings are numbered 0–8 along the track. Rings 1–7 are the stations, in route
 * order. Ring 0 is where the metro comes in from when the journey starts ([MetroEntry]); ring 8 is
 * where it leaves to alone at the end, after Stație 7 ([MetroExit]). Neither has a screen of its
 * own. Every hop to the next ring is a straight segment of the solid track.
 */
internal val route = listOf(
    Station(
        Res.string.station_name_1, Res.drawable.station_tag_1,
        Offset(619f, 1291f), AudioTrack.Station1, Res.drawable.toy_1, // Iepuraș
    ),
    Station(
        Res.string.station_name_2, Res.drawable.station_tag_2,
        Offset(994f, 1298f), AudioTrack.Station2, Res.drawable.toy_2, // ursuleț "I love you"
    ),
    Station(
        Res.string.station_name_3, Res.drawable.station_tag_3,
        Offset(1217f, 1367f), AudioTrack.Station3, Res.drawable.toy_3, // pistol
    ),
    Station(
        Res.string.station_name_4, Res.drawable.station_tag_4,
        Offset(1433f, 1542f), AudioTrack.Station4, Res.drawable.toy_4, // dinozaur
    ),
    Station(
        Res.string.station_name_5, Res.drawable.station_tag_5,
        Offset(1675f, 1400f), AudioTrack.Station5, Res.drawable.toy_5, // mașină de poliție
    ),
    Station(
        Res.string.station_name_6, Res.drawable.station_tag_6,
        Offset(1857f, 1370f), AudioTrack.Station6, Res.drawable.toy_6, // ceas
    ),
    Station(
        Res.string.station_name_7, Res.drawable.station_tag_7,
        Offset(1990f, 1054f), AudioTrack.Station7, Res.drawable.toy_7, // Spiderman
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
 * The metro's way to every station, from the station before (or from ring 0 to Stație 1): 30 s,
 * whatever the distance, with the station's story already playing (Oana, 2026-12-19).
 */
internal const val RideMillis = 30_000

/**
 * At the last station the metro leaves alone for ring 8 while its story still plays: from 3:25 to
 * 3:31 into Stație 7's recording (Oana, 2026-12-19). The abandoned backpack's alarm comes after.
 */
internal const val ExitStartMillis = 205_000L
internal const val ExitEndMillis = 211_000L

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
