plugins {
    id("barakat.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.datetime)
            implementation(projects.core.common)
        }
    }
}

compose.resources {
    packageOfResClass = "kg.barakat.core.designsystem.resources"
    publicResClass = true
}
