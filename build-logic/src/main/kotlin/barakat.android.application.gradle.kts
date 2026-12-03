// AGP 9: Kotlin встроен в AGP, отдельный плагин kotlin-android не нужен.
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    compileSdk = libs.version("android-compileSdk").toInt()
    defaultConfig {
        minSdk = libs.version("android-minSdk").toInt()
        targetSdk = libs.version("android-targetSdk").toInt()
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}
