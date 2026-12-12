package com.oanatopan.artproject.sumar.audio

/**
 * Every recording the app ships: a fixed set, known at build time, one per station. Each entry is
 * a file in this module's `composeResources/files/audio/`, bundled into the app on both platforms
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
    Station1("station_1.m4a"),
    Station2("station_2.m4a"),
    Station3("station_3.m4a"),
    Station4("station_4.m4a"),
    Station5("station_5.m4a"),
    Station6("station_6.m4a"),
    Station7("station_7.m4a"),
    ;

    /** The path the generated `Res` finds the file by. */
    internal val resourcePath: String get() = "files/audio/$fileName"
}
