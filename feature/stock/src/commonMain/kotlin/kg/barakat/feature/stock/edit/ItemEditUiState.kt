package kg.barakat.feature.stock.edit

import androidx.compose.runtime.Immutable
import kg.barakat.core.common.format.toMoneyOrNull
import kg.barakat.core.model.ItemKind
import kg.barakat.core.model.Money
import kg.barakat.core.model.NewRecipeItem
import kg.barakat.core.ui.item.ItemDraft
import kg.barakat.core.ui.recipe.RecipeRow
import kg.barakat.core.ui.recipe.toRecipeLines
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
internal data class ItemEditUiState(
    val kind: ItemKind = ItemKind.Goods,
    val draft: ItemDraft = ItemDraft(),
    val canProduce: Boolean = false,
    val recipe: ImmutableList<RecipeRow> = persistentListOf(),
    val activeId: String? = null,
    val isSaving: Boolean = false,
    val hasError: Boolean = false,
) {
    val kinds: ImmutableList<ItemKind>
        get() = if (canProduce) ProductionKinds else StockKinds

    val asksSalePrice: Boolean get() = kind == ItemKind.Goods

    val isProduct: Boolean get() = kind == ItemKind.Product

    val unitCost: Money
        get() = recipe.fold(Money.Zero) { total, row -> total + row.component.costOf(row.qty) }

    val newProduct: NewRecipeItem?
        get() {
            val lines = recipe.toRecipeLines()
            if (draft.name.isBlank() || lines.isEmpty()) return null
            return NewRecipeItem(
                name = draft.name.trim(),
                kind = ItemKind.Product,
                retailPrice = draft.salePrice.toMoneyOrNull(),
                lines = lines,
            )
        }

    val canSave: Boolean
        get() = !isSaving && if (isProduct) {
            newProduct != null
        } else {
            draft.toNewStockItem(kind, asksSalePrice) != null
        }

    private companion object {
        val StockKinds = persistentListOf(ItemKind.Goods, ItemKind.Raw)
        val ProductionKinds = persistentListOf(ItemKind.Goods, ItemKind.Raw, ItemKind.Product)
    }
}

internal sealed interface ItemEditAction {
    data class KindChanged(val kind: ItemKind) : ItemEditAction
    data class DraftChanged(val draft: ItemDraft) : ItemEditAction
    data class ActivateComponent(val componentId: String) : ItemEditAction
    data class IncrementComponent(val componentId: String) : ItemEditAction
    data class DecrementComponent(val componentId: String) : ItemEditAction
    data object Save : ItemEditAction
    data object Back : ItemEditAction
}
