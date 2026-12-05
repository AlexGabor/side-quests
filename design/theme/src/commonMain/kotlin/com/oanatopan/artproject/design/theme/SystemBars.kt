package com.oanatopan.artproject.design.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.staticCompositionLocalOf

/** Switches status-bar icons between dark and light. Android's MainActivity provides it; elsewhere a no-op. */
fun interface SystemBarsController {
    fun setDarkStatusBarIcons(dark: Boolean)
}

val LocalSystemBarsController = staticCompositionLocalOf { SystemBarsController { } }

/** Dark or light status-bar icons while this is on screen; back to dark (for the cream screens) after. */
@Composable
fun StatusBarIcons(dark: Boolean) {
    val controller = LocalSystemBarsController.current
    DisposableEffect(controller, dark) {
        controller.setDarkStatusBarIcons(dark)
        onDispose { controller.setDarkStatusBarIcons(true) }
    }
}
