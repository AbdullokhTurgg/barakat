plugins {
    id("barakat.kmp.library")
    id("barakat.kotlin.serialization")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.common)
        }
    }
}
