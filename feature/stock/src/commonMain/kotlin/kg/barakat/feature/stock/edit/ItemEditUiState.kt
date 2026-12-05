package kg.barakat.feature.stock.edit

import androidx.compose.runtime.Immutable
import kg.barakat.core.model.ItemKind
import kg.barakat.core.ui.item.ItemDraft

@Immutable
internal data class ItemEditUiState(
    val kind: ItemKind = ItemKind.Goods,
    val draft: ItemDraft = ItemDraft(),
    val isSaving: Boolean = false,
    val hasError: Boolean = false,
) {
    val asksSalePrice: Boolean get() = kind == ItemKind.Goods

    val canSave: Boolean
        get() = !isSaving && draft.toNewStockItem(kind, asksSalePrice) != null
}

internal sealed interface ItemEditAction {
    data class KindChanged(val kind: ItemKind) : ItemEditAction
    data class DraftChanged(val draft: ItemDraft) : ItemEditAction
    data object Save : ItemEditAction
    data object Back : ItemEditAction
}
