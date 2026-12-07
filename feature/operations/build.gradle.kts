plugins {
    id("barakat.kmp.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.data)
            implementation(projects.core.ui)
        }
    }
}

compose.resources {
    packageOfResClass = "kg.barakat.feature.operations.resources"
}
