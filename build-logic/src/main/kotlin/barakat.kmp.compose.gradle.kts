plugins {
    id("barakat.kmp.library")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

kotlin {
    android {
        androidResources.enable = true
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.library("compose-runtime"))
            implementation(libs.library("compose-foundation"))
            implementation(libs.library("compose-ui"))
            implementation(libs.library("compose-material3"))
            implementation(libs.library("compose-components-resources"))
            implementation(libs.library("compose-ui-tooling-preview"))
            implementation(libs.library("androidx-lifecycle-viewmodel-compose"))
            implementation(libs.library("androidx-lifecycle-runtime-compose"))
            implementation(libs.library("kotlinx-collections-immutable"))
        }
        androidMain.dependencies {
            implementation(libs.library("compose-ui-tooling"))
        }
    }
}

dependencies {
    "androidRuntimeClasspath"(libs.library("compose-ui-tooling"))
}
