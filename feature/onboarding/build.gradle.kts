plugins {
    id("barakat.kmp.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.data)
            implementation(projects.core.auth)
            implementation(libs.qrose)
        }
    }
}

compose.resources {
    packageOfResClass = "kg.barakat.feature.onboarding.resources"
}
