package kg.barakat.feature.onboarding.language

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kg.barakat.core.data.settings.LanguageRepository
import kg.barakat.core.model.AppLanguage
import kg.barakat.core.navigation.Navigator
import kg.barakat.core.navigation.OnboardingRoute
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
internal class LanguageViewModel(
    private val languages: LanguageRepository,
    private val navigator: Navigator,
) : ViewModel() {

    val state: StateFlow<LanguageUiState> = languages.language
        .map(::toUiState)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = toUiState(languages.language.value),
        )

    fun onAction(action: LanguageAction) {
        when (action) {
            is LanguageAction.Select -> languages.select(action.language)
            LanguageAction.Continue -> {
                languages.select(state.value.selected)
                navigator.navigate(OnboardingRoute.Login)
            }
        }
    }

    private fun toUiState(language: AppLanguage?) =
        language?.let(::LanguageUiState) ?: LanguageUiState()
}
