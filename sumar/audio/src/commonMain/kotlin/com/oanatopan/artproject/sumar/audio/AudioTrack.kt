package com.oanatopan.artproject.sumar.audio

/**
 * Every recording the app ships: a fixed set, known at build time, one per station, one per
 * announcement on the Anunțuri screen, and a sound loop (`LoopingAudio`). Each entry is a
 * file in this module's `composeResources/files/audio/`, bundled into the app on both platforms
 * (Android assets, the iOS app bundle). Nothing is downloaded.
 *
 * - To replace a recording, overwrite its file and keep the name.
 * - To add one, put the file in that folder and add an entry here.
 * - `AudioTrackFilesTest` fails the build's tests if an entry has no file.
 *
 * Any format both platforms decode is fine. AAC in `.m4a` is the safest: exact length and exact
 * seeking everywhere. `.mp3` also works; just change the extension here.
 */
enum class AudioTrack(internal val fileName: String) {
    // The stations (team export `myairbridge-EXPORT_SUNET_INTEGRAL_261218`).
    Station1("station_1.mp3"),
    Station2("station_2.mp3"),
    Station3("station_3.mp3"),
    Station4("station_4.mp3"),
    Station5("station_5.mp3"),
    Station6("station_6.mp3"),
    Station7("station_7.mp3"),

    // The Anunțuri screen (team export `myairbridge-EXPORT_SUNET_INTEGRAL_261218`, folder ANUNTURI).
    Announcement2015("announcement_2015.mp3"),
    Announcement2020("announcement_2020.mp3"),
    Announcement2021("announcement_2021.mp3"),
    Announcement2025("announcement_2025.mp3"),
    AnnouncementFemicid("announcement_femicid.mp3"),

    // The sound loop, played over and over (same export).
    /**
     * `Bucla_Statie.mp3`: under the intro ("Cum funcționează") for as long as it's shown, and
     * behind "Următoarea stație", once a station's story has ended.
     */
    StationLoop("loop_station.mp3"),
    ;

    /** The path the generated `Res` finds the file by. */
    internal val resourcePath: String get() = "files/audio/$fileName"
}
