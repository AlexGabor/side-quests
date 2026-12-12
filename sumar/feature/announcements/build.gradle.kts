plugins {
    alias(libs.plugins.sidequests.compose.multiplatform.library)
}

kotlin {
    android {
        namespace = "com.oanatopan.artproject.sumar.feature.announcements"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.design.theme)
            implementation(projects.sumar.feature.player)
            // api: AnnouncementsScreen takes the AudioPlayerFactory that each app builds.
            api(projects.sumar.audio)
            implementation(libs.compose.material3)
            implementation(compose.materialIconsExtended)
            // LifecycleEventEffect, to pause the announcement while the app is off screen.
            implementation(libs.androidx.lifecycle.runtimeCompose)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
