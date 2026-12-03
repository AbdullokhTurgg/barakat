import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction

abstract class GenerateSupabaseConfigTask : DefaultTask() {
    @get:Input abstract val packageName: Property<String>
    @get:Input abstract val url: Property<String>
    @get:Input abstract val publishableKey: Property<String>
    @get:Input abstract val googleWebClientId: Property<String>
    @get:OutputDirectory abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val url = url.get().trim()
        val key = publishableKey.get().trim()
        val googleClientId = googleWebClientId.get().trim()
        if (url.isEmpty() || key.isEmpty()) {
            logger.warn("Supabase is not configured: set supabase.url and supabase.publishableKey")
        }
        require(!key.startsWith("sb_secret_") && "service_role" !in key) {
            "Only the publishable key may be shipped in the app"
        }
        val pkg = packageName.get()
        val dir = outputDir.get().asFile.resolve(pkg.replace('.', '/')).apply { mkdirs() }
        dir.resolve("SupabaseConfig.kt").writeText(
            """
            |package $pkg
            |
            |internal object SupabaseConfig {
            |    const val URL: String = "${url.escaped()}"
            |    const val PUBLISHABLE_KEY: String = "${key.escaped()}"
            |    const val GOOGLE_WEB_CLIENT_ID: String = "${googleClientId.escaped()}"
            |}
            |
            """.trimMargin(),
        )
    }

    private fun String.escaped() =
        replace("\\", "\\\\").replace("\"", "\\\"").replace("$", "\\$")
}
