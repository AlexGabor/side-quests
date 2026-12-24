package com.oanatopan.artproject.sumar.feature.journey

import org.jetbrains.compose.resources.StringResource

/**
 * Where the visitor is on the route: enough to reopen the journey exactly there after the app has
 * been closed. [station] counts from 0 (0 = Stație 1).
 *
 * A ride between stations is never kept as such: it's saved as its destination, since a ride
 * always ends there.
 */
data class JourneyProgress(
    val station: Int = 0,
    /**
     * The station's audio has ended: reopened, the toy is already in the backpack and the
     * station's "Următoarea stație" button is showing.
     */
    val audioFinished: Boolean = false,
    /** How far into the station's audio the visitor got, in seconds. */
    val audioSeconds: Int = 0,
)

/** The name on the station's tag ("Olivia"), e.g. to say where a saved journey picks up. */
val JourneyProgress.stationName: StringResource
    get() = route[station.coerceIn(route.indices)].name
