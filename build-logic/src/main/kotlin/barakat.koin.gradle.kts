plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("io.insert-koin.compiler.plugin")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project.dependencies.platform(libs.library("koin-bom")))
            implementation(libs.library("koin-core"))
            implementation(libs.library("koin-annotations"))
        }
    }
}
