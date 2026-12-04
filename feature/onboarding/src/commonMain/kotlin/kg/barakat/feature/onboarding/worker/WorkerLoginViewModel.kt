package kg.barakat.feature.onboarding.worker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kg.barakat.core.auth.worker.WorkerAuthError
import kg.barakat.core.auth.worker.WorkerAuthException
import kg.barakat.core.auth.worker.WorkerAuthRepository
import kg.barakat.core.navigation.HomeRoute
import kg.barakat.core.navigation.Navigator
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
internal class WorkerLoginViewModel(
    private val auth: WorkerAuthRepository,
    private val navigator: Navigator,
) : ViewModel() {

    private val mutableState = MutableStateFlow(WorkerLoginUiState())
    val state: StateFlow<WorkerLoginUiState> = mutableState.asStateFlow()

    private var previewJob: Job? = null

    fun onAction(action: WorkerLoginAction) {
        when (action) {
            is WorkerLoginAction.CodeChanged -> onCodeChanged(action.value)
            is WorkerLoginAction.PinChanged -> mutableState.update {
                it.copy(pin = action.value, error = null)
            }
            WorkerLoginAction.Login -> login()
            WorkerLoginAction.Back -> viewModelScope.launch {
                auth.cancel()
                navigator.back()
            }
        }
    }

    private fun onCodeChanged(code: String) {
        if (code == state.value.code) return
        previewJob?.cancel()
        mutableState.update { WorkerLoginUiState(code = code) }
        if (code.length < CODE_LENGTH) return
        mutableState.update { it.copy(isBusy = true) }
        previewJob = viewModelScope.launch {
            auth.preview(code)
                .onSuccess { preview ->
                    mutableState.update { it.copy(preview = preview, isBusy = false) }
                }
                .onFailure(::showError)
        }
    }

    private fun login() {
        val current = state.value
        if (!current.canLogin) return
        mutableState.update { it.copy(isBusy = true, error = null) }
        viewModelScope.launch {
            auth.login(current.code, current.pin)
                .onSuccess { navigator.resetTo(HomeRoute.WorkerHome) }
                .onFailure { error ->
                    showError(error)
                    mutableState.update { it.copy(pin = "") }
                }
        }
    }

    private fun showError(error: Throwable) {
        val reason = (error as? WorkerAuthException)?.error ?: WorkerAuthError.Network
        mutableState.update { it.copy(isBusy = false, error = reason) }
    }
}
