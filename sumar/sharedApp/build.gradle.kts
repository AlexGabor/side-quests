import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    alias(libs.plugins.sidequests.compose.multiplatform.library)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    android {
        namespace = "com.oanatopan.artproject.sumar.sharedApp"
    }

    // The iOS targets themselves come from the convention plugin; only the binary they produce is
    // this module's business. Static, so nothing else needs to link a second framework alongside
    // it — Swift only ever calls `MainViewController()`.
    targets.withType<KotlinNativeTarget>().configureEach {
        binaries.framework {
            baseName = "SumarShared"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.sumar.feature.title)
            implementation(projects.sumar.feature.player)
            implementation(projects.sumar.feature.credits)
            // api: ProgressStore, which the platform apps implement or construct, speaks in the
            // journey module's JourneyProgress.
            api(projects.sumar.feature.journey)
            // api: App() takes an AudioPlayerFactory, which the platform apps build.
            api(projects.sumar.audio)
            implementation(projects.sumar.feature.text)
            implementation(projects.sumar.feature.announcements)
            implementation(projects.design.theme)
            implementation(projects.design.navigation)
            implementation(libs.compose.material3)
            implementation(libs.kotlinx.serialization.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
