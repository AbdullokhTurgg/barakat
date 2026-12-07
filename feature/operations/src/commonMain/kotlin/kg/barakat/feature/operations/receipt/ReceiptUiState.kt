package kg.barakat.feature.operations.receipt

import androidx.compose.runtime.Immutable
import kg.barakat.core.common.format.toMoneyOrNull
import kg.barakat.core.common.format.toQtyOrNull
import kg.barakat.core.model.Money
import kg.barakat.core.model.Qty
import kg.barakat.core.model.StockComponent
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
internal data class ReceiptItem(val component: StockComponent, val stock: Qty) {
    val unitSize: Qty get() = component.baseUnitsPerPurchaseUnit ?: Qty.of(1)
}

@Immutable
internal data class ReceiptUiState(
    val items: ImmutableList<ReceiptItem> = persistentListOf(),
    val selected: ReceiptItem? = null,
    val quantity: String = "1",
    val price: String = "",
    val supplierPaid: Boolean = true,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val hasError: Boolean = false,
) {
    val units: Qty get() = quantity.toQtyOrNull() ?: Qty.Zero

    val unitPrice: Money? get() = price.toMoneyOrNull()

    val baseQty: Qty
        get() = Qty(units.milli * (selected?.unitSize?.milli ?: 0) / Qty.MILLI_PER_UNIT)

    val stockAfter: Qty? get() = selected?.let { it.stock + baseQty }

    val total: Money?
        get() = unitPrice?.let { Money(it.tiyin * units.milli / Qty.MILLI_PER_UNIT) }

    val priceChange: Money?
        get() {
            val last = selected?.component?.purchasePrice ?: return null
            return unitPrice?.minus(last)?.takeIf { it != Money.Zero }
        }

    val canSave: Boolean get() = selected != null && units.isPositive && !isSaving
}

internal sealed interface ReceiptAction {
    data class Select(val item: ReceiptItem) : ReceiptAction
    data object ChangeItem : ReceiptAction
    data class QuantityChanged(val value: String) : ReceiptAction
    data object Increment : ReceiptAction
    data object Decrement : ReceiptAction
    data class PriceChanged(val value: String) : ReceiptAction
    data class PaidChanged(val paid: Boolean) : ReceiptAction
    data object Save : ReceiptAction
    data object Back : ReceiptAction
}
