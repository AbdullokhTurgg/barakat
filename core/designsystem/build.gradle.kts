plugins {
    id("barakat.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.datetime)
        }
    }
}

compose.resources {
    packageOfResClass = "kg.barakat.core.designsystem.resources"
    publicResClass = true
}
