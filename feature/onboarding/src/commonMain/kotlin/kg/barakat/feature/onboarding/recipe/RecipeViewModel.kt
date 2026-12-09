package kg.barakat.feature.onboarding.recipe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kg.barakat.core.common.format.toMoneyOrNull
import kg.barakat.core.data.item.ItemRepository
import kg.barakat.core.model.BaseUnit
import kg.barakat.core.model.NewRecipeItem
import kg.barakat.core.model.Qty
import kg.barakat.core.navigation.Navigator
import kg.barakat.core.navigation.OnboardingRoute
import kg.barakat.core.ui.recipe.RecipeRow
import kg.barakat.core.ui.recipe.stepDown
import kg.barakat.core.ui.recipe.stepUp
import kg.barakat.core.ui.recipe.toRecipeLines
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
internal class RecipeViewModel(
    @InjectedParam private val mode: RecipeMode,
    private val items: ItemRepository,
    private val navigator: Navigator,
) : ViewModel() {

    private val mutableState = MutableStateFlow(RecipeUiState(mode = mode))
    val state: StateFlow<RecipeUiState> = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            val components = items.components(mode.componentKinds).getOrDefault(emptyList())
            mutableState.update { state ->
                state.copy(
                    rows = components.map(::RecipeRow).toImmutableList(),
                    activeId = components.firstOrNull()?.id,
                    isLoading = false,
                )
            }
        }
    }

    fun onAction(action: RecipeAction) {
        when (action) {
            is RecipeAction.NameChanged -> mutableState.update { it.copy(name = action.value) }
            is RecipeAction.RetailPriceChanged -> mutableState.update {
                it.copy(retailPrice = action.value)
            }
            is RecipeAction.Activate -> mutableState.update {
                it.copy(activeId = action.componentId)
            }
            is RecipeAction.Increment -> updateQty(action.componentId, Qty::stepUp)
            is RecipeAction.Decrement -> updateQty(action.componentId, Qty::stepDown)
            RecipeAction.Save -> save()
            RecipeAction.Skip -> navigator.navigate(OnboardingRoute.Expenses)
            RecipeAction.Back -> navigator.back()
        }
    }

    private fun updateQty(id: String, change: (Qty, BaseUnit) -> Qty) {
        mutableState.update { state ->
            state.copy(
                rows = state.rows.map { row ->
                    when (row.component.id) {
                        id -> row.copy(qty = change(row.qty, row.component.baseUnit))
                        else -> row
                    }
                }.toImmutableList(),
            )
        }
    }

    private fun save() {
        val current = state.value
        if (!current.canSave) return
        val item = NewRecipeItem(
            name = current.name,
            kind = mode.itemKind,
            retailPrice = current.retailPrice.toMoneyOrNull(),
            lines = current.rows.toRecipeLines(),
        )
        mutableState.update { it.copy(isSaving = true, hasError = false) }
        viewModelScope.launch {
            items.createRecipeItem(item)
                .onSuccess { navigator.navigate(OnboardingRoute.Expenses) }
                .onFailure { mutableState.update { it.copy(isSaving = false, hasError = true) } }
        }
    }
}
