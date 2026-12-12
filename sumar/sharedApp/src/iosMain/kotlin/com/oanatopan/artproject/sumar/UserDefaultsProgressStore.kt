package com.oanatopan.artproject.sumar

import com.oanatopan.artproject.sumar.feature.journey.JourneyProgress
import platform.Foundation.NSUserDefaults

/** [ProgressStore] in the app's standard NSUserDefaults, iOS's counterpart to SharedPreferences. */
internal class UserDefaultsProgressStore : ProgressStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun load(): JourneyProgress? {
        if (defaults.objectForKey(ProgressKeys.STATION) == null) return null
        return JourneyProgress(
            station = defaults.integerForKey(ProgressKeys.STATION).toInt(),
            audioFinished = defaults.boolForKey(ProgressKeys.AUDIO_FINISHED),
            audioSeconds = defaults.integerForKey(ProgressKeys.AUDIO_SECONDS).toInt(),
        )
    }

    override fun save(progress: JourneyProgress) {
        defaults.setInteger(progress.station.toLong(), forKey = ProgressKeys.STATION)
        defaults.setBool(progress.audioFinished, forKey = ProgressKeys.AUDIO_FINISHED)
        defaults.setInteger(progress.audioSeconds.toLong(), forKey = ProgressKeys.AUDIO_SECONDS)
    }

    override fun clear() {
        ProgressKeys.all.forEach { defaults.removeObjectForKey(it) }
    }
}
