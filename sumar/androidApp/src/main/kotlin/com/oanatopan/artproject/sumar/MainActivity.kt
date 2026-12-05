package com.oanatopan.artproject.sumar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import com.oanatopan.artproject.design.theme.LocalSystemBarsController
import com.oanatopan.artproject.design.theme.SystemBarsController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val insets = WindowCompat.getInsetsController(window, window.decorView)
        insets.isAppearanceLightStatusBars = true // dark icons, for the cream screens
        val systemBars = SystemBarsController { dark -> insets.isAppearanceLightStatusBars = dark }

        setContent {
            CompositionLocalProvider(LocalSystemBarsController provides systemBars) {
                App()
            }
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
