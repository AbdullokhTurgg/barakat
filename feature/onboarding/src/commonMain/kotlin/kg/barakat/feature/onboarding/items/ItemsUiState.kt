package kg.barakat.feature.onboarding.items

import androidx.compose.runtime.Immutable
import kg.barakat.core.model.BusinessType
import kg.barakat.core.model.NewStockItem
import kg.barakat.core.ui.item.ItemDraft
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
internal data class ItemsUiState(
    val businessType: BusinessType? = null,
    val saved: ImmutableList<NewStockItem> = persistentListOf(),
    val draft: ItemDraft? = ItemDraft(),
    val suggestions: ImmutableList<ItemSuggestion> = persistentListOf(),
    val isSaving: Boolean = false,
    val hasError: Boolean = false,
) {
    val asksSalePrice: Boolean get() = businessType == BusinessType.Trade
}

internal sealed interface ItemsAction {
    data class SuggestionPicked(val suggestion: ItemSuggestion, val name: String) : ItemsAction
    data object AddOwn : ItemsAction
    data class DraftChanged(val draft: ItemDraft) : ItemsAction
    data object SaveDraft : ItemsAction
    data object CancelDraft : ItemsAction
    data object Continue : ItemsAction
}
