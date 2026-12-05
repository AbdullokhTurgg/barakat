package kg.barakat.feature.operations.sale

import androidx.compose.runtime.Immutable
import kg.barakat.core.common.format.toQtyOrNull
import kg.barakat.core.model.Money
import kg.barakat.core.model.PriceType
import kg.barakat.core.model.Qty
import kg.barakat.core.model.SaleItem
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
internal data class SaleUiState(
    val items: ImmutableList<SaleItem> = persistentListOf(),
    val selected: SaleItem? = null,
    val priceType: PriceType = PriceType.Retail,
    val quantity: String = "1",
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val hasError: Boolean = false,
    val notEnoughStock: Qty? = null,
    val canRecordProduction: Boolean = false,
) {
    val saleUnits: Qty get() = quantity.toQtyOrNull() ?: Qty.Zero

    val total: Money get() = selected?.totalFor(saleUnits, priceType) ?: Money.Zero

    val canSave: Boolean
        get() = selected?.priceOf(priceType) != null && saleUnits.isPositive && !isSaving
}

internal sealed interface SaleAction {
    data class Select(val item: SaleItem) : SaleAction
    data object ChangeItem : SaleAction
    data class PriceTypeChanged(val type: PriceType) : SaleAction
    data class QuantityChanged(val value: String) : SaleAction
    data object Increment : SaleAction
    data object Decrement : SaleAction
    data object Save : SaleAction
    data object SellAvailable : SaleAction
    data object RecordProduction : SaleAction
    data object DismissNotEnough : SaleAction
    data object Back : SaleAction
}
