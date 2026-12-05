plugins {
    id("barakat.kmp.compose")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.core.model)
            implementation(projects.core.common)
            implementation(projects.core.designsystem)
        }
    }
}

compose.resources {
    packageOfResClass = "kg.barakat.core.ui.resources"
}
