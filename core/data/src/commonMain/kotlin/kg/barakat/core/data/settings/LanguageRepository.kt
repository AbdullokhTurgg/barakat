package kg.barakat.core.data.settings

import kg.barakat.core.model.AppLanguage
import kotlinx.coroutines.flow.StateFlow

interface LanguageRepository {
    val language: StateFlow<AppLanguage?>

    fun select(language: AppLanguage)
}
