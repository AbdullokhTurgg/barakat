plugins {
    id("barakat.kmp.library")
    id("barakat.kotlin.serialization")
    id("barakat.koin")
}

val generateSupabaseConfig = tasks.register<GenerateSupabaseConfigTask>("generateSupabaseConfig") {
    packageName.set("kg.barakat.core.data.remote")
    url.set(localSecret("supabase.url", "SUPABASE_URL"))
    publishableKey.set(localSecret("supabase.publishableKey", "SUPABASE_PUBLISHABLE_KEY"))
    googleWebClientId.set(localSecret("google.webClientId", "GOOGLE_WEB_CLIENT_ID"))
    outputDir.set(layout.buildDirectory.dir("generated/supabaseConfig/kotlin"))
}

kotlin {
    sourceSets {
        commonMain {
            kotlin.srcDir(generateSupabaseConfig.map { it.outputDir })
            dependencies {
                implementation(projects.core.common)
                api(projects.core.model)
                implementation(libs.multiplatform.settings)
                implementation(libs.kotlinx.datetime)
                api(project.dependencies.platform(libs.supabase.bom))
                api(libs.supabase.auth)
                api(libs.supabase.postgrest)
                api(libs.supabase.compose.auth)
            }
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
    }
}
