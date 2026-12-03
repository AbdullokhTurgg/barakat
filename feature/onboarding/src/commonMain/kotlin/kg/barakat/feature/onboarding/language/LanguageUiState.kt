package kg.barakat.feature.onboarding.language

import androidx.compose.runtime.Immutable
import kg.barakat.core.model.AppLanguage

@Immutable
internal data class LanguageUiState(val selected: AppLanguage = AppLanguage.Default)

internal sealed interface LanguageAction {
    data class Select(val language: AppLanguage) : LanguageAction
    data object Continue : LanguageAction
}
