plugins {
    alias(libs.plugins.sidequests.compose.multiplatform.library)
}

kotlin {
    android {
        namespace = "com.oanatopan.artproject.sumar.feature.journey"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.design.theme)
            implementation(projects.sumar.feature.player)
            // api: JourneyScreen takes the AudioPlayerFactory that each app builds.
            api(projects.sumar.audio)
            implementation(libs.compose.material3)
            // LifecycleEventEffect, to pause the station audio while the app is off screen.
            implementation(libs.androidx.lifecycle.runtimeCompose)
        }
    }
}
