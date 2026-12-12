package com.oanatopan.artproject.sumar

import android.content.Context
import com.oanatopan.artproject.sumar.feature.journey.JourneyProgress

/**
 * [ProgressStore] in the app's own SharedPreferences file. `apply()` updates the in-memory copy
 * at once and writes to disk in the background; Android flushes pending writes when the app is
 * stopped, so closing it right after a change still keeps that change.
 */
class SharedPreferencesProgressStore(context: Context) : ProgressStore {
    private val prefs = context.getSharedPreferences("sumar_progress", Context.MODE_PRIVATE)

    override fun load(): JourneyProgress? {
        if (!prefs.contains(ProgressKeys.STATION)) return null
        return JourneyProgress(
            station = prefs.getInt(ProgressKeys.STATION, 0),
            audioFinished = prefs.getBoolean(ProgressKeys.AUDIO_FINISHED, false),
            audioSeconds = prefs.getInt(ProgressKeys.AUDIO_SECONDS, 0),
        )
    }

    override fun save(progress: JourneyProgress) {
        prefs.edit()
            .putInt(ProgressKeys.STATION, progress.station)
            .putBoolean(ProgressKeys.AUDIO_FINISHED, progress.audioFinished)
            .putInt(ProgressKeys.AUDIO_SECONDS, progress.audioSeconds)
            .apply()
    }

    override fun clear() {
        prefs.edit().clear().apply()
    }
}
