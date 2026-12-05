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
            implementation(libs.multiplatform.settings)
            implementation(libs.kotlincrypto.sha2)
            implementation(libs.kotlincrypto.random)
        }
    }
}
