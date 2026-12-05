plugins {
    id("barakat.kmp.feature")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.data)
        }
    }
}

compose.resources {
    packageOfResClass = "kg.barakat.feature.operations.resources"
}
