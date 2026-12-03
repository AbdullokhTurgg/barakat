package kg.barakat.feature.onboarding.recipe

import androidx.compose.runtime.Immutable
import kg.barakat.core.common.format.toMoneyOrNull
import kg.barakat.core.model.Money
import kg.barakat.core.model.Qty
import kg.barakat.core.model.StockComponent
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
internal data class RecipeRow(val component: StockComponent, val qty: Qty = Qty.Zero)

@Immutable
internal data class RecipeUiState(
    val mode: RecipeMode = RecipeMode.Product,
    val name: String = "",
    val retailPrice: String = "",
    val rows: ImmutableList<RecipeRow> = persistentListOf(),
    val activeId: String? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val hasError: Boolean = false,
) {
    val unitCost: Money
        get() = rows.fold(Money.Zero) { total, row -> total + row.component.costOf(row.qty) }

    val canSave: Boolean
        get() = name.isNotBlank() && !isSaving &&
            (!mode.requiresLines || rows.any { it.qty.isPositive }) &&
            (!mode.requiresPrice || retailPrice.toMoneyOrNull() != null)
}

internal sealed interface RecipeAction {
    data class NameChanged(val value: String) : RecipeAction
    data class RetailPriceChanged(val value: String) : RecipeAction
    data class Activate(val componentId: String) : RecipeAction
    data class Increment(val componentId: String) : RecipeAction
    data class Decrement(val componentId: String) : RecipeAction
    data object Save : RecipeAction
    data object Skip : RecipeAction
    data object Back : RecipeAction
}
