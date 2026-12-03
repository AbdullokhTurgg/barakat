plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(libs.gradlePlugin.android)
    implementation(libs.gradlePlugin.kotlin)
    implementation(libs.gradlePlugin.composeCompiler)
    implementation(libs.gradlePlugin.composeMultiplatform)
    implementation(libs.gradlePlugin.kotlinSerialization)
    implementation(libs.gradlePlugin.koinCompiler)
}
