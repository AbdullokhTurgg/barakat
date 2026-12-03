plugins {
    id("barakat.kmp.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.data)
            implementation(projects.core.auth)
        }
    }
}

compose.resources {
    packageOfResClass = "kg.barakat.feature.onboarding.resources"
}
