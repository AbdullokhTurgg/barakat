package kg.barakat.feature.onboarding.items

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kg.barakat.core.data.item.ItemRepository
import kg.barakat.core.data.membership.MembershipRepository
import kg.barakat.core.model.BusinessType
import kg.barakat.core.model.ItemKind
import kg.barakat.core.navigation.Navigator
import kg.barakat.core.navigation.OnboardingRoute
import kg.barakat.core.navigation.Route
import kg.barakat.core.ui.item.ItemDraft
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
internal class ItemsViewModel(
    private val items: ItemRepository,
    private val memberships: MembershipRepository,
    private val navigator: Navigator,
) : ViewModel() {

    private val mutableState = MutableStateFlow(ItemsUiState())
    val state: StateFlow<ItemsUiState> = mutableState.asStateFlow()

    private val usedSuggestions = mutableSetOf<ItemSuggestion>()

    init {
        viewModelScope.launch {
            val type = memberships.current()?.businessType ?: BusinessType.Production
            mutableState.update { it.copy(businessType = type, suggestions = suggestionsFor(type)) }
        }
    }

    fun onAction(action: ItemsAction) {
        when (action) {
            is ItemsAction.SuggestionPicked -> pickSuggestion(action.suggestion, action.name)
            ItemsAction.AddOwn -> mutableState.update { it.copy(draft = ItemDraft()) }
            is ItemsAction.DraftChanged -> mutableState.update { it.copy(draft = action.draft) }
            ItemsAction.SaveDraft -> saveDraft()
            ItemsAction.CancelDraft -> mutableState.update { it.copy(draft = null) }
            ItemsAction.Continue -> navigator.navigate(nextRoute())
        }
    }

    private fun pickSuggestion(suggestion: ItemSuggestion, name: String) {
        usedSuggestions += suggestion
        mutableState.update {
            it.copy(
                draft = suggestion.toDraft(name),
                suggestions = suggestionsFor(it.businessType),
            )
        }
    }

    private fun saveDraft() {
        val current = state.value
        if (current.isSaving) return
        val kind = kindFor(current.businessType)
        val item = current.draft?.toNewStockItem(kind, current.asksSalePrice) ?: return
        mutableState.update { it.copy(isSaving = true, hasError = false) }
        viewModelScope.launch {
            items.createStockItem(item)
                .onSuccess {
                    mutableState.update {
                        it.copy(
                            saved = (it.saved + item).toPersistentList(),
                            draft = null,
                            isSaving = false,
                        )
                    }
                }
                .onFailure { mutableState.update { it.copy(isSaving = false, hasError = true) } }
        }
    }

    private fun suggestionsFor(type: BusinessType?) = ItemSuggestion.entries
        .filter { it.businessType == type && it !in usedSuggestions }
        .toImmutableList()

    private fun kindFor(type: BusinessType?) =
        if (type == BusinessType.Production) ItemKind.Raw else ItemKind.Goods

    private fun nextRoute(): Route = when (state.value.businessType) {
        BusinessType.Service -> OnboardingRoute.Service
        BusinessType.Trade -> OnboardingRoute.Expenses
        else -> OnboardingRoute.Recipe
    }
}
