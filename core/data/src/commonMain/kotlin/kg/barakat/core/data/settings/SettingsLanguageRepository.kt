package kg.barakat.core.data.settings

import com.russhwolf.settings.Settings
import kg.barakat.core.model.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.core.annotation.Single

@Single(binds = [LanguageRepository::class])
internal class SettingsLanguageRepository(private val settings: Settings) : LanguageRepository {

    private val state = MutableStateFlow(AppLanguage.fromTag(settings.getStringOrNull(KEY)))

    override val language: StateFlow<AppLanguage?> = state.asStateFlow()

    override fun select(language: AppLanguage) {
        settings.putString(KEY, language.tag)
        state.value = language
    }

    private companion object {
        const val KEY = "app_language"
    }
}
