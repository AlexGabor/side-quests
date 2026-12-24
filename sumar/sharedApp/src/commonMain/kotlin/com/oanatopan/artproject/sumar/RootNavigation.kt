package com.oanatopan.artproject.sumar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import com.alexgabor.design.navigation.RisoNavigation
import com.alexgabor.design.navigation.rememberDeepLinkedBackStack
import com.oanatopan.artproject.sumar.audio.AudioPlayerFactory
import com.oanatopan.artproject.sumar.feature.announcements.AnnouncementsScreen
import com.oanatopan.artproject.sumar.feature.credits.CreditsScreen
import com.oanatopan.artproject.sumar.feature.journey.JourneyProgress
import com.oanatopan.artproject.sumar.feature.journey.JourneyScreen
import com.oanatopan.artproject.sumar.feature.journey.stationName
import com.oanatopan.artproject.sumar.feature.text.IntroScreen
import com.oanatopan.artproject.sumar.feature.title.TitleScreen
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.stringResource

/**
 * Title → Intro → Journey → Announcements, or Title → Journey to continue a saved journey. At the
 * end of the journey, once the last station's story has ended, the app goes to Anunțuri by itself.
 * Title → Announcements, Title → Credits and Announcements → Credits are side trips that back
 * returns from. Back from Anunțuri always goes to Title (2026-12-19).
 * `RisoNavigation` is `design:navigation`'s generic NavDisplay wrapper (not tied to the Riso theme
 * despite the name). No SUMAR deep links yet.
 */
@Serializable
internal sealed interface RootDestination : NavKey {
    @Serializable data object Title : RootDestination
    @Serializable data object Intro : RootDestination
    @Serializable data object Journey : RootDestination
    @Serializable data object Credits : RootDestination
    @Serializable data object Announcements : RootDestination
}

/**
 * The journey is saved in [progressStore] as it goes. While one is saved, the title screen offers
 * CONTINUĂ (straight back into it) and DE LA ÎNCEPUT (the intro, like START) instead of START.
 * A journey begun from the intro replaces the saved one; reaching the end clears it.
 */
@Composable
fun RootNavigation(progressStore: ProgressStore, audioPlayers: AudioPlayerFactory) {
    val nav = rememberDeepLinkedBackStack(RootDestination.serializer()) { listOf(RootDestination.Title) }
    val backStack = nav.backStack

    // The saved journey as state, so the title screen always shows what is saved right now,
    // including on the way back from the journey. Only the title screen reads it, so the
    // once-a-second updates while audio plays don't recompose anything else.
    val saved = remember { mutableStateOf(progressStore.load()) }
    val saveProgress = { progress: JourneyProgress ->
        progressStore.save(progress)
        saved.value = progress
    }
    val clearProgress = {
        progressStore.clear()
        saved.value = null
    }

    // Never pop the last screen: a double-tap on back would otherwise leave nothing to show.
    val goBack = { if (backStack.size > 1) backStack.removeLastOrNull() }
    // Only from the screen on top, so a double-tap can't stack the same screen twice.
    val open = { from: RootDestination, next: RootDestination ->
        if (backStack.last() == from) backStack.add(next)
    }
    val openFromTitle = { next: RootDestination -> open(RootDestination.Title, next) }
    // Intro → Journey and the end of the journey → Announcements replace the top screen, so back
    // skips past it to Title.
    val replaceTop = { next: RootDestination -> backStack[backStack.lastIndex] = next }
    // Back to the title screen, from however deep. A second tap on the way there does nothing.
    val goHome = {
        while (backStack.size > 1 && backStack.last() != RootDestination.Title) backStack.removeLastOrNull()
        if (backStack.last() != RootDestination.Title) replaceTop(RootDestination.Title)
    }

    RisoNavigation(
        nav = nav,
        entryProvider = entryProvider {
            entry<RootDestination.Title> {
                TitleScreen(
                    resumeAt = saved.value?.let { stringResource(it.stationName) },
                    onContinueClick = { openFromTitle(RootDestination.Journey) },
                    // START, or DE LA ÎNCEPUT while a journey is saved: the saved one stays until the
                    // new one actually begins, so backing out of the intro still offers CONTINUĂ.
                    onStartClick = { openFromTitle(RootDestination.Intro) },
                    onCreditsClick = { openFromTitle(RootDestination.Credits) },
                    onAnnouncementsClick = { openFromTitle(RootDestination.Announcements) },
                )
            }
            entry<RootDestination.Intro> {
                IntroScreen(
                    audioPlayers = audioPlayers,
                    onBackClick = goBack,
                    onContinueClick = {
                        clearProgress() // a new journey, from Stație 1
                        replaceTop(RootDestination.Journey)
                    },
                )
            }
            entry<RootDestination.Journey> {
                // Nothing saved means a new journey (the intro's button clears it), which opens with
                // the metro coming in to Stație 1. CONTINUĂ picks up where the journey stopped.
                val stored = remember { progressStore.load() }
                JourneyScreen(
                    audioPlayers = audioPlayers,
                    startFrom = stored ?: JourneyProgress(),
                    playEntrance = stored == null,
                    onProgressChange = saveProgress,
                    onBackClick = goBack,
                    // Stație 7's story has ended: the end of the journey. Called by the journey
                    // itself, with no button to tap (Oana, 2026-12-24).
                    onFinish = {
                        clearProgress() // the end of the route: nothing left to continue
                        if (backStack.last() == RootDestination.Journey) replaceTop(RootDestination.Announcements)
                    },
                )
            }
            entry<RootDestination.Credits> {
                CreditsScreen(onBackClick = goBack)
            }
            entry<RootDestination.Announcements> {
                AnnouncementsScreen(
                    audioPlayers = audioPlayers,
                    onBackClick = goHome,
                    onCreditsClick = { open(RootDestination.Announcements, RootDestination.Credits) },
                )
            }
        },
    )
}
