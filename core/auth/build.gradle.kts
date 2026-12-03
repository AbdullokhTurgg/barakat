plugins {
    id("barakat.kmp.compose")
    id("barakat.kotlin.serialization")
    id("barakat.koin")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
            implementation(projects.core.data)
            implementation(libs.koin.compose)
            api(projects.core.model)
        }
    }
}
