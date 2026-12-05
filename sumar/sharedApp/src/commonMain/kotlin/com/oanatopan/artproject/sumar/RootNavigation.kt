package com.oanatopan.artproject.sumar

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import com.alexgabor.design.navigation.RisoNavigation
import com.alexgabor.design.navigation.rememberDeepLinkedBackStack
import com.oanatopan.artproject.sumar.feature.credits.CreditsScreen
import com.oanatopan.artproject.sumar.feature.journey.JourneyScreen
import com.oanatopan.artproject.sumar.feature.text.IntroScreen
import com.oanatopan.artproject.sumar.feature.title.TitleScreen
import kotlinx.serialization.Serializable

/**
 * Title → Intro → Journey → Credits. `RisoNavigation` is `design:navigation`'s generic NavDisplay
 * wrapper (not tied to the Riso theme despite the name). No SUMAR deep links yet.
 */
@Serializable
internal sealed interface RootDestination : NavKey {
    @Serializable data object Title : RootDestination
    @Serializable data object Intro : RootDestination
    @Serializable data object Journey : RootDestination
    @Serializable data object Credits : RootDestination
}

@Composable
fun RootNavigation() {
    val nav = rememberDeepLinkedBackStack(RootDestination.serializer()) { listOf(RootDestination.Title) }
    val backStack = nav.backStack

    // Never pop the last screen: a double-tap on back would otherwise leave nothing to show.
    val goBack = { if (backStack.size > 1) backStack.removeLastOrNull() }
    // Intro → Journey and Journey → Credits replace the top screen, so back skips past it to Title.
    val replaceTop = { next: RootDestination -> backStack[backStack.lastIndex] = next }

    RisoNavigation(
        nav = nav,
        entryProvider = entryProvider {
            entry<RootDestination.Title> {
                TitleScreen(
                    onStartClick = { backStack.add(RootDestination.Intro) },
                    onCreditsClick = { backStack.add(RootDestination.Credits) },
                )
            }
            entry<RootDestination.Intro> {
                IntroScreen(onBackClick = goBack, onContinueClick = { replaceTop(RootDestination.Journey) })
            }
            entry<RootDestination.Journey> {
                JourneyScreen(onBackClick = goBack, onFinish = { replaceTop(RootDestination.Credits) })
            }
            entry<RootDestination.Credits> {
                CreditsScreen(onBackClick = goBack)
            }
        },
    )
}
