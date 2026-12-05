plugins {
    id("barakat.kmp.compose")
    id("barakat.kotlin.serialization")
    id("barakat.koin")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.navigation3.runtime)
            implementation(libs.navigation3.ui)
        }
    }
}
