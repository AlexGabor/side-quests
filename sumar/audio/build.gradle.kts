plugins {
    alias(libs.plugins.sidequests.compose.multiplatform.library)
}

compose.resources {
    packageOfResClass = "com.oanatopan.artproject.sumar.audio"
    generateResClass = always
    // Private on purpose: other modules name recordings through AudioTrack, never by file path.
    publicResClass = false
}

kotlin {
    android {
        namespace = "com.oanatopan.artproject.sumar.audio"

        // Compose resources only reach the APK (as assets) with Android resources enabled.
        androidResources { enable = true }
    }

    sourceSets {
        commonMain.dependencies {
            // api: AudioPlayer.state is a StateFlow.
            api(libs.kotlinx.coroutines.core)
            implementation(libs.compose.components.resources)
            // LocalLifecycleOwner, so LoopingAudio pauses while the app is off screen.
            implementation(libs.androidx.lifecycle.runtimeCompose)
        }
        androidMain.dependencies {
            implementation(libs.androidx.media3.exoplayer)
        }
        jvmTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
