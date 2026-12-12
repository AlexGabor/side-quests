package com.oanatopan.artproject.sumar

import com.oanatopan.artproject.sumar.feature.journey.JourneyProgress

/**
 * Keeps the visitor's place on the route between launches, so closing the app doesn't lose it.
 * Android keeps it in SharedPreferences (`SharedPreferencesProgressStore`), iOS in NSUserDefaults
 * (`UserDefaultsProgressStore`). Reads are synchronous: the first screen depends on them.
 */
interface ProgressStore {
    /** The journey to continue, or null if none was started or the last one was finished. */
    fun load(): JourneyProgress?

    fun save(progress: JourneyProgress)

    /** Forget the journey: the visitor starts over, or reached the end. */
    fun clear()
}

/** Keeps nothing past the process; for previews. */
class InMemoryProgressStore(private var progress: JourneyProgress? = null) : ProgressStore {
    override fun load(): JourneyProgress? = progress

    override fun save(progress: JourneyProgress) {
        this.progress = progress
    }

    override fun clear() {
        progress = null
    }
}

/** The same key names on both platforms. */
internal object ProgressKeys {
    const val STATION = "progress_station"
    const val AUDIO_FINISHED = "progress_audio_finished"
    const val AUDIO_SECONDS = "progress_audio_seconds"

    val all = listOf(STATION, AUDIO_FINISHED, AUDIO_SECONDS)
}
