package com.oanatopan.artproject.design.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.staticCompositionLocalOf

/** Switches status-bar icons between dark and light. Android's MainActivity provides it; elsewhere a no-op. */
fun interface SystemBarsController {
    fun setDarkStatusBarIcons(dark: Boolean)
}

val LocalSystemBarsController = staticCompositionLocalOf { SystemBarsController { } }

/**
 * Dark or light status-bar icons while this is in the composition; back to dark after. The app
 * calls it once, for light icons on the night sky that's behind every screen. (Per-screen calls
 * fought each other: on the way from one screen to the next, the old screen's "back to dark" runs
 * after the new screen has set its own.)
 */
@Composable
fun StatusBarIcons(dark: Boolean) {
    val controller = LocalSystemBarsController.current
    DisposableEffect(controller, dark) {
        controller.setDarkStatusBarIcons(dark)
        onDispose { controller.setDarkStatusBarIcons(true) }
    }
}
