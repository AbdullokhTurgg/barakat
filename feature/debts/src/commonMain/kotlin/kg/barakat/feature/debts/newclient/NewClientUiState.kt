package kg.barakat.feature.debts.newclient

import androidx.compose.runtime.Immutable
import kg.barakat.core.model.NewClient

@Immutable
internal data class NewClientUiState(
    val name: String = "",
    val phone: String = "",
    val note: String = "",
    val isSaving: Boolean = false,
    val hasError: Boolean = false,
) {
    val canSave: Boolean get() = name.isNotBlank() && !isSaving

    fun toNewClient() = NewClient(name = name, phone = phone, note = note)
}

internal sealed interface NewClientAction {
    data class NameChanged(val value: String) : NewClientAction
    data class PhoneChanged(val value: String) : NewClientAction
    data class NoteChanged(val value: String) : NewClientAction
    data class ContactPicked(val contact: PickedContact) : NewClientAction
    data object Save : NewClientAction
    data object Back : NewClientAction
}
