plugins {
    id("barakat.android.application")
}

android {
    namespace = "kg.barakat"

    defaultConfig {
        applicationId = "kg.barakat.app"
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
}

dependencies {
    implementation(projects.composeApp)
    implementation(libs.compose.runtime)
    implementation(libs.androidx.activity.compose)
}
