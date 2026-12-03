import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.version(alias: String): String =
    findVersion(alias).get().requiredVersion

internal fun VersionCatalog.library(alias: String): Provider<MinimalExternalModuleDependency> =
    findLibrary(alias).get()

internal fun Project.moduleNamespace(): String =
    "kg.barakat." + path.removePrefix(":").replace(':', '.').replace("-", "")

fun Project.localSecret(key: String, env: String): String {
    val file = rootProject.file("local.properties")
    val fromFile = file.takeIf { it.exists() }?.let { local ->
        java.util.Properties().apply { local.inputStream().use(::load) }.getProperty(key)
    }
    return fromFile ?: System.getenv(env).orEmpty()
}
