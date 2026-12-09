package kg.barakat.feature.operations.production

import androidx.compose.runtime.Immutable
import kg.barakat.core.common.format.toQtyOrNull
import kg.barakat.core.model.ProductionItem
import kg.barakat.core.model.Qty
import kg.barakat.core.model.StockRow
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList

@Immutable
internal data class Consumption(val component: StockRow, val amount: Qty) {
    val stockAfter: Qty get() = component.qty - amount

    val isShort: Boolean get() = amount > component.qty

    val daysLeft: Int?
        get() = component.dailyUse
            ?.takeIf { it.isPositive && amount.isPositive }
            ?.let { maxOf(stockAfter.milli / it.milli, 0).toInt() }
}

@Immutable
internal data class ProductionUiState(
    val authorName: String = "",
    val items: ImmutableList<ProductionItem> = persistentListOf(),
    val stock: ImmutableMap<String, StockRow> = persistentMapOf(),
    val selected: ProductionItem? = null,
    val quantity: String = "1",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val hasError: Boolean = false,
) {
    val units: Qty get() = quantity.toQtyOrNull() ?: Qty.Zero

    val produced: Qty get() = selected?.toBaseUnits(units) ?: Qty.Zero

    val consumption: ImmutableList<Consumption>
        get() {
            val item = selected ?: return persistentListOf()
            return item.recipe.mapNotNull { line ->
                stock[line.componentId]?.let { Consumption(it, item.consumption(line, produced)) }
            }.toImmutableList()
        }

    val shortage: Consumption? get() = consumption.firstOrNull { it.isShort }

    val runningLow: Consumption?
        get() = consumption
            .filter { (it.daysLeft ?: Int.MAX_VALUE) <= LowDays }
            .minByOrNull { it.daysLeft ?: Int.MAX_VALUE }

    val canSave: Boolean get() = selected != null && units.isPositive && !isSaving

    private companion object {
        const val LowDays = 3
    }
}

internal sealed interface ProductionAction {
    data class Select(val item: ProductionItem) : ProductionAction
    data object ChangeItem : ProductionAction
    data class QuantityChanged(val value: String) : ProductionAction
    data object Increment : ProductionAction
    data object Decrement : ProductionAction
    data object Save : ProductionAction
    data object Back : ProductionAction
}
