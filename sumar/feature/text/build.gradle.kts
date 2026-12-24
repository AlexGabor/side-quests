plugins {
    alias(libs.plugins.sidequests.compose.multiplatform.library)
}

kotlin {
    android {
        namespace = "com.oanatopan.artproject.sumar.feature.text"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.design.theme)
            // api: IntroScreen takes the AudioPlayerFactory that each app builds (Bucla_Statie).
            api(projects.sumar.audio)
            implementation(libs.compose.material3)
        }
    }
}
