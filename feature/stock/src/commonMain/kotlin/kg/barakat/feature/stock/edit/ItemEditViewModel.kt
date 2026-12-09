package kg.barakat.feature.stock.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kg.barakat.core.data.item.ItemRepository
import kg.barakat.core.data.membership.MembershipRepository
import kg.barakat.core.model.BaseUnit
import kg.barakat.core.model.BusinessType
import kg.barakat.core.model.ItemKind
import kg.barakat.core.model.Qty
import kg.barakat.core.navigation.Navigator
import kg.barakat.core.ui.recipe.RecipeRow
import kg.barakat.core.ui.recipe.stepDown
import kg.barakat.core.ui.recipe.stepUp
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
internal class ItemEditViewModel(
    private val items: ItemRepository,
    private val memberships: MembershipRepository,
    private val navigator: Navigator,
) : ViewModel() {

    private val mutableState = MutableStateFlow(ItemEditUiState())
    val state: StateFlow<ItemEditUiState> = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            if (memberships.current()?.businessType != BusinessType.Production) return@launch
            val raw = items.components(setOf(ItemKind.Raw)).getOrDefault(emptyList())
            mutableState.update { state ->
                state.copy(
                    canProduce = true,
                    recipe = raw.map(::RecipeRow).toImmutableList(),
                    activeId = raw.firstOrNull()?.id,
                )
            }
        }
    }

    fun onAction(action: ItemEditAction) {
        when (action) {
            is ItemEditAction.KindChanged -> mutableState.update { it.copy(kind = action.kind) }
            is ItemEditAction.DraftChanged -> mutableState.update { it.copy(draft = action.draft) }
            is ItemEditAction.ActivateComponent -> mutableState.update {
                it.copy(activeId = action.componentId)
            }
            is ItemEditAction.IncrementComponent -> updateQty(action.componentId, Qty::stepUp)
            is ItemEditAction.DecrementComponent -> updateQty(action.componentId, Qty::stepDown)
            ItemEditAction.Save -> save()
            ItemEditAction.Back -> navigator.back()
        }
    }

    private fun updateQty(id: String, change: (Qty, BaseUnit) -> Qty) {
        mutableState.update { state ->
            state.copy(
                recipe = state.recipe.map { row ->
                    if (row.component.id == id) {
                        row.copy(qty = change(row.qty, row.component.baseUnit))
                    } else {
                        row
                    }
                }.toImmutableList(),
            )
        }
    }

    private fun save() {
        val current = state.value
        if (!current.canSave) return
        mutableState.update { it.copy(isSaving = true, hasError = false) }
        viewModelScope.launch {
            val result = if (current.isProduct) {
                current.newProduct?.let { items.createRecipeItem(it) }
            } else {
                current.draft.toNewStockItem(current.kind, current.asksSalePrice)
                    ?.let { items.createStockItem(it) }
            } ?: return@launch
            result
                .onSuccess { navigator.back() }
                .onFailure { mutableState.update { it.copy(isSaving = false, hasError = true) } }
        }
    }
}
