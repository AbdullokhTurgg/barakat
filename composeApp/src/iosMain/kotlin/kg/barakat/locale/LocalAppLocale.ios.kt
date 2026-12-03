package kg.barakat.locale

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import platform.Foundation.NSLocale
import platform.Foundation.NSUserDefaults
import platform.Foundation.preferredLanguages

actual object LocalAppLocale {
    private const val LANGUAGES_KEY = "AppleLanguages"
    private val systemDefault = NSLocale.preferredLanguages.first() as String
    private val localAppLocale = staticCompositionLocalOf { systemDefault }

    actual val current: String
        @Composable get() = localAppLocale.current

    @Composable
    actual infix fun provides(value: String?): ProvidedValue<*> {
        val defaults = NSUserDefaults.standardUserDefaults
        value?.let { defaults.setObject(listOf(it), LANGUAGES_KEY) }
            ?: defaults.removeObjectForKey(LANGUAGES_KEY)
        return localAppLocale provides (value ?: systemDefault)
    }
}
