package kg.barakat.feature.operations.sale

import androidx.compose.runtime.Immutable
import kg.barakat.core.common.format.toMoneyOrNull
import kg.barakat.core.common.format.toQtyOrNull
import kg.barakat.core.model.Client
import kg.barakat.core.model.Money
import kg.barakat.core.model.PriceType
import kg.barakat.core.model.Qty
import kg.barakat.core.model.SaleItem
import kg.barakat.core.model.SalePayment
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.datetime.LocalDate

internal enum class PayMode { Paid, Credit, Partial }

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
    val payMode: PayMode = PayMode.Paid,
    val clients: ImmutableList<Client> = persistentListOf(),
    val client: Client? = null,
    val dueDate: LocalDate? = null,
    val paidNow: String = "",
    val isClientSheetOpen: Boolean = false,
    val clientQuery: String = "",
) {
    val saleUnits: Qty get() = quantity.toQtyOrNull() ?: Qty.Zero

    val total: Money get() = selected?.totalFor(saleUnits, priceType) ?: Money.Zero

    val isCredit: Boolean get() = payMode != PayMode.Paid

    val paidNowAmount: Money
        get() = paidNow.toMoneyOrNull()
            ?.takeIf { payMode == PayMode.Partial }
            ?: Money.Zero

    val debt: Money get() = total - paidNowAmount

    val payment: SalePayment?
        get() = when (payMode) {
            PayMode.Paid -> SalePayment.Paid
            PayMode.Credit, PayMode.Partial -> client?.let {
                SalePayment.Credit(clientId = it.id, dueDate = dueDate, paidNow = paidNowAmount)
            }
        }

    val filteredClients: ImmutableList<Client>
        get() = clients.filter { it.name.contains(clientQuery.trim(), ignoreCase = true) }
            .toImmutableList()

    private val isPartialValid: Boolean
        get() = payMode != PayMode.Partial ||
            paidNowAmount > Money.Zero && paidNowAmount < total

    val canSave: Boolean
        get() = selected?.priceOf(priceType) != null && saleUnits.isPositive && !isSaving &&
            payment != null && isPartialValid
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
    data class PayModeChanged(val mode: PayMode) : SaleAction
    data object OpenClients : SaleAction
    data object CloseClients : SaleAction
    data class ClientQueryChanged(val value: String) : SaleAction
    data class ClientSelected(val client: Client) : SaleAction
    data object NewClient : SaleAction
    data class DueDateChanged(val date: LocalDate) : SaleAction
    data class PaidNowChanged(val value: String) : SaleAction
    data object Back : SaleAction
}
