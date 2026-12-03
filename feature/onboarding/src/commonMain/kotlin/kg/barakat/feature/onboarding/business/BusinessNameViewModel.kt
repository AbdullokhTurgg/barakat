package kg.barakat.feature.onboarding.business

import androidx.lifecycle.ViewModel
import kg.barakat.core.navigation.Navigator
import kg.barakat.core.navigation.OnboardingRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
internal class BusinessNameViewModel(private val navigator: Navigator) : ViewModel() {

    private val mutableState = MutableStateFlow(BusinessNameUiState())
    val state: StateFlow<BusinessNameUiState> = mutableState.asStateFlow()

    fun onAction(action: BusinessNameAction) {
        when (action) {
            is BusinessNameAction.NameChanged -> mutableState.update {
                it.copy(name = action.value)
            }
            is BusinessNameAction.CityChanged -> mutableState.update {
                it.copy(city = action.value)
            }
            is BusinessNameAction.Continue -> onContinue(action.defaultCity)
        }
    }

    private fun onContinue(defaultCity: String) {
        val current = state.value
        if (!current.canContinue) return
        navigator.navigate(
            OnboardingRoute.BusinessType(
                name = current.name.trim(),
                city = current.city.trim().ifEmpty { defaultCity },
            ),
        )
    }
}
