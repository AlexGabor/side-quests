rootProject.name = "SideQuests"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")

    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    // Not FAIL_ON_PROJECT_REPOS: the wasm target builds through webpack, and Kotlin fetches its own
    // Node and Yarn by adding repositories from the project side. Declaring the same ones here does
    // not satisfy the strict mode — it objects to the plugin adding any at all — and the alternative,
    // pointing the build at a Node already on the machine, would make it depend on whichever version
    // happens to be installed. Settings repositories still win for everything else.
    repositoriesMode = RepositoriesMode.PREFER_SETTINGS

    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()

        // Where Kotlin's own Node, Yarn and Binaryen come from. With settings repositories taking
        // precedence the plugin's own declarations are ignored, so these have to be spelled out here
        // or the toolchain is looked for on Maven Central and not found. Each is narrowed to the
        // single module it serves. Binaryen only comes into play for production wasm builds, which
        // run it to optimise the output.
        ivy("https://nodejs.org/dist") {
            name = "Node.js distributions"
            patternLayout { artifact("v[revision]/[artifact](-v[revision]-[classifier]).[ext]") }
            metadataSources { artifact() }
            content { includeModule("org.nodejs", "node") }
        }
        ivy("https://github.com/yarnpkg/yarn/releases/download") {
            name = "Yarn distributions"
            patternLayout { artifact("v[revision]/[artifact](-v[revision]).[ext]") }
            metadataSources { artifact() }
            content { includeModule("com.yarnpkg", "yarn") }
        }
        ivy("https://github.com/WebAssembly/binaryen/releases/download") {
            name = "Binaryen distributions"
            patternLayout { artifact("version_[revision]/binaryen-version_[revision]-[classifier].[ext]") }
            metadataSources { artifact() }
            content { includeModule("com.github.webassembly", "binaryen") }
        }
    }
}

include(":bookplate:androidApp")
include(":bookplate:core:library:api")
include(":bookplate:core:library:impl")
include(":bookplate:core:library:test")
include(":bookplate:core:player:api")
include(":bookplate:core:player:impl")
include(":bookplate:core:player:test")
include(":bookplate:feature:home")
include(":bookplate:feature:player")
include(":bookplate:sharedApp")
include(":pacer:androidApp")
include(":pacer:core:settings:api")
include(":pacer:core:settings:impl")
include(":pacer:core:settings:test")
include(":pacer:desktopApp")
include(":pacer:feature:home")
include(":pacer:feature:settings")
include(":pacer:sharedApp")
include(":pacer:webApp")
include(":tools:stamp:androidApp")
include(":tools:stamp:shared")
include(":design:riso")
include(":design:risoDemo:androidApp")
include(":design:risoDemo:sharedApp")
include(":design:risoRecorder")
include(":design:navigation")
include(":lib:appstateurl:api")
include(":lib:appstateurl:impl")
include(":lib:appstateurl:test")
include(":lib:audiometadata")
include(":lib:coroutine:dispatchers")
include(":lib:coroutine:test")
include(":lib:documentaccess:api")
include(":lib:documentaccess:impl")
include(":lib:documentaccess:test")
include(":lib:extension:compose")
include(":lib:launch")

// SUMAR — Bucharest metro audio-guide app (scaffolded to match the Figma design)
include(":design:theme")
include(":sumar:sharedApp")
include(":sumar:androidApp")
include(":sumar:feature:title")
include(":sumar:feature:player")
include(":sumar:feature:credits")
include(":sumar:feature:journey")
include(":sumar:feature:text")
include(":sumar:feature:announcements")
include(":sumar:audio")
include(":lib:share:api")
include(":lib:share:impl")
include(":lib:share:test")
