package kg.barakat.feature.onboarding.pinlock

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kg.barakat.core.auth.pin.PinStore
import kg.barakat.core.auth.worker.WorkerAuthRepository
import kg.barakat.core.navigation.HomeRoute
import kg.barakat.core.navigation.Navigator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@Immutable
internal data class PinLockUiState(val pin: String = "", val isWrong: Boolean = false)

@KoinViewModel
internal class PinLockViewModel(
    private val pinStore: PinStore,
    private val auth: WorkerAuthRepository,
    private val navigator: Navigator,
) : ViewModel() {

    private val mutableState = MutableStateFlow(PinLockUiState())
    val state: StateFlow<PinLockUiState> = mutableState.asStateFlow()

    fun onPinChange(pin: String) {
        mutableState.value = PinLockUiState(pin = pin)
        if (pin.length < PIN_LENGTH) return
        if (pinStore.verify(pin)) {
            navigator.resetTo(HomeRoute.WorkerHome)
        } else {
            mutableState.value = PinLockUiState(isWrong = true)
        }
    }

    fun onOtherCode() {
        viewModelScope.launch { auth.cancel() }
    }

    private companion object {
        const val PIN_LENGTH = 4
    }
}
