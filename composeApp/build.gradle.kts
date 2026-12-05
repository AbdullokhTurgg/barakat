plugins {
    id("barakat.kmp.compose")
    id("barakat.koin")
}

kotlin {
    listOf(iosArm64(), iosSimulatorArm64()).forEach { target ->
        target.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.core.designsystem)
            implementation(projects.core.navigation)
            implementation(projects.core.data)
            implementation(projects.core.auth)
            implementation(projects.feature.onboarding)
            implementation(projects.feature.home)
            implementation(projects.feature.operations)
            implementation(projects.feature.stock)
            implementation(projects.feature.debts)
            implementation(projects.feature.reports)
            implementation(projects.feature.settings)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.navigation3.ui)
            implementation(libs.androidx.lifecycle.viewmodel.navigation3)
        }
    }
}

compose.resources {
    packageOfResClass = "kg.barakat.resources"
}
