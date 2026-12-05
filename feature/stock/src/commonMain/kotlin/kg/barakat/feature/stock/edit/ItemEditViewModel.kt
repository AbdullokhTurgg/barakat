package kg.barakat.feature.stock.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kg.barakat.core.data.item.ItemRepository
import kg.barakat.core.navigation.Navigator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
internal class ItemEditViewModel(
    private val items: ItemRepository,
    private val navigator: Navigator,
) : ViewModel() {

    private val mutableState = MutableStateFlow(ItemEditUiState())
    val state: StateFlow<ItemEditUiState> = mutableState.asStateFlow()

    fun onAction(action: ItemEditAction) {
        when (action) {
            is ItemEditAction.KindChanged -> mutableState.update { it.copy(kind = action.kind) }
            is ItemEditAction.DraftChanged -> mutableState.update { it.copy(draft = action.draft) }
            ItemEditAction.Save -> save()
            ItemEditAction.Back -> navigator.back()
        }
    }

    private fun save() {
        val current = state.value
        if (!current.canSave) return
        val item = current.draft.toNewStockItem(current.kind, current.asksSalePrice) ?: return
        mutableState.update { it.copy(isSaving = true, hasError = false) }
        viewModelScope.launch {
            items.createStockItem(item)
                .onSuccess { navigator.back() }
                .onFailure { mutableState.update { it.copy(isSaving = false, hasError = true) } }
        }
    }
}
