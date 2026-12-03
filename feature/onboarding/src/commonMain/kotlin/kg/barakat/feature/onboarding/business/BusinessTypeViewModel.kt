package kg.barakat.feature.onboarding.business

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kg.barakat.core.data.business.BusinessRepository
import kg.barakat.core.navigation.Navigator
import kg.barakat.core.navigation.OnboardingRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
internal class BusinessTypeViewModel(
    @InjectedParam private val route: OnboardingRoute.BusinessType,
    private val businesses: BusinessRepository,
    private val navigator: Navigator,
) : ViewModel() {

    private val mutableState = MutableStateFlow(BusinessTypeUiState())
    val state: StateFlow<BusinessTypeUiState> = mutableState.asStateFlow()

    fun onAction(action: BusinessTypeAction) {
        when (action) {
            is BusinessTypeAction.Select -> mutableState.update { it.copy(selected = action.type) }
            BusinessTypeAction.Continue -> createBusiness()
            BusinessTypeAction.Back -> navigator.back()
        }
    }

    private fun createBusiness() {
        if (state.value.isSaving) return
        mutableState.update { it.copy(isSaving = true, hasError = false) }
        viewModelScope.launch {
            businesses.create(route.name, route.city, state.value.selected)
                .onSuccess { navigator.resetTo(OnboardingRoute.Items) }
                .onFailure { mutableState.update { it.copy(isSaving = false, hasError = true) } }
        }
    }
}
