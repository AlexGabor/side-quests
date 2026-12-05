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
            implementation(libs.compose.material3)
        }
    }
}
