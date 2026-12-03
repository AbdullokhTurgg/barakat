plugins {
    id("barakat.kmp.compose")
    id("barakat.koin")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
            implementation(projects.core.data)
            implementation(libs.koin.compose)
        }
    }
}
