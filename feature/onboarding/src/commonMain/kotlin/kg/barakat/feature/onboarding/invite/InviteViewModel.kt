package kg.barakat.feature.onboarding.invite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kg.barakat.core.data.worker.WorkerRepository
import kg.barakat.core.navigation.Navigator
import kg.barakat.core.navigation.OnboardingRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
internal class InviteViewModel(
    private val workers: WorkerRepository,
    private val navigator: Navigator,
) : ViewModel() {

    private val mutableState = MutableStateFlow(InviteUiState())
    val state: StateFlow<InviteUiState> = mutableState.asStateFlow()

    fun onAction(action: InviteAction) {
        when (action) {
            is InviteAction.NameChanged -> mutableState.update { it.copy(name = action.value) }
            is InviteAction.JobChanged -> mutableState.update { it.copy(jobTitle = action.value) }
            is InviteAction.PeriodChanged -> mutableState.update { it.copy(period = action.period) }
            is InviteAction.SalaryChanged -> mutableState.update { it.copy(salary = action.value) }
            InviteAction.CreateCode -> createCode()
            InviteAction.Done -> navigator.navigate(OnboardingRoute.Ready)
            InviteAction.Back -> navigator.back()
        }
    }

    private fun createCode() {
        val current = state.value
        val worker = current.toNewWorker() ?: return
        if (current.isSaving) return
        mutableState.update { it.copy(isSaving = true, hasError = false) }
        viewModelScope.launch {
            workers.invite(worker)
                .onSuccess { invite ->
                    mutableState.update { it.copy(invite = invite, isSaving = false) }
                }
                .onFailure { mutableState.update { it.copy(isSaving = false, hasError = true) } }
        }
    }
}
