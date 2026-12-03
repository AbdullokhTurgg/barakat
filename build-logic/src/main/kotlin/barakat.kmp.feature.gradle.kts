plugins {
    id("barakat.kmp.compose")
    id("barakat.kotlin.serialization")
    id("barakat.koin")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":core:common"))
            implementation(project(":core:designsystem"))
            implementation(project(":core:navigation"))
            implementation(libs.library("koin-compose"))
            implementation(libs.library("koin-compose-viewmodel"))
        }
    }
}
