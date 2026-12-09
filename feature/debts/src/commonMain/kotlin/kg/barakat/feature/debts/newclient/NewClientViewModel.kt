package kg.barakat.feature.debts.newclient

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kg.barakat.core.data.client.ClientRepository
import kg.barakat.core.navigation.Navigator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
internal class NewClientViewModel(
    private val clients: ClientRepository,
    private val navigator: Navigator,
) : ViewModel() {

    private val mutableState = MutableStateFlow(NewClientUiState())
    val state: StateFlow<NewClientUiState> = mutableState.asStateFlow()

    fun onAction(action: NewClientAction) {
        when (action) {
            is NewClientAction.NameChanged -> mutableState.update { it.copy(name = action.value) }
            is NewClientAction.PhoneChanged -> mutableState.update { it.copy(phone = action.value) }
            is NewClientAction.NoteChanged -> mutableState.update { it.copy(note = action.value) }
            is NewClientAction.ContactPicked -> mutableState.update { state ->
                state.copy(
                    name = action.contact.name.ifBlank { state.name },
                    phone = action.contact.phone ?: state.phone,
                )
            }
            NewClientAction.Save -> save()
            NewClientAction.Back -> navigator.back()
        }
    }

    private fun save() {
        val current = state.value
        if (!current.canSave) return
        mutableState.update { it.copy(isSaving = true, hasError = false) }
        viewModelScope.launch {
            clients.create(current.toNewClient())
                .onSuccess { navigator.back() }
                .onFailure { mutableState.update { it.copy(isSaving = false, hasError = true) } }
        }
    }
}
