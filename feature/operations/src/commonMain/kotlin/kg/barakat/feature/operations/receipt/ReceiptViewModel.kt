package kg.barakat.feature.operations.receipt

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kg.barakat.core.common.format.formatAmount
import kg.barakat.core.common.format.formatSomFraction
import kg.barakat.core.data.item.ItemRepository
import kg.barakat.core.data.operation.OperationRepository
import kg.barakat.core.data.stock.StockRepository
import kg.barakat.core.model.ItemKind
import kg.barakat.core.model.NewReceipt
import kg.barakat.core.model.Qty
import kg.barakat.core.navigation.Navigator
import kg.barakat.core.navigation.OperationsRoute
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
internal class ReceiptViewModel(
    @InjectedParam private val route: OperationsRoute.Receipt,
    private val itemsRepository: ItemRepository,
    private val stockRepository: StockRepository,
    private val operations: OperationRepository,
    private val navigator: Navigator,
) : ViewModel() {

    private val mutableState = MutableStateFlow(ReceiptUiState())
    val state: StateFlow<ReceiptUiState> = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            val components = async {
                itemsRepository.components(StockKinds).getOrDefault(emptyList())
            }
            val stock = async { stockRepository.stock().getOrDefault(emptyList()) }
            val stockById = stock.await().associate { it.itemId to it.qty }
            val items = components.await().map { ReceiptItem(it, stockById[it.id] ?: Qty.Zero) }
            mutableState.update { it.copy(items = items.toImmutableList(), isLoading = false) }
            items.firstOrNull { it.component.id == route.itemId }?.let(::select)
        }
    }

    fun onAction(action: ReceiptAction) {
        when (action) {
            is ReceiptAction.Select -> select(action.item)
            ReceiptAction.ChangeItem -> mutableState.update { it.copy(selected = null) }
            is ReceiptAction.QuantityChanged -> mutableState.update {
                it.copy(quantity = action.value)
            }
            ReceiptAction.Increment -> changeQuantity(Qty.of(1))
            ReceiptAction.Decrement -> changeQuantity(Qty.of(-1))
            is ReceiptAction.PriceChanged -> mutableState.update { it.copy(price = action.value) }
            is ReceiptAction.PaidChanged -> mutableState.update {
                it.copy(supplierPaid = action.paid)
            }
            ReceiptAction.Save -> save()
            ReceiptAction.Back -> navigator.back()
        }
    }

    private fun select(item: ReceiptItem) {
        val lastPrice = item.component.purchasePrice?.formatSomFraction(maxFractionDigits = 2)
        mutableState.update { it.copy(selected = item, price = lastPrice.orEmpty()) }
    }

    private fun changeQuantity(delta: Qty) {
        mutableState.update { state ->
            val next = maxOf(state.units + delta, Qty.Zero)
            state.copy(quantity = next.formatAmount(maxFractionDigits = 3))
        }
    }

    private fun save() {
        val current = state.value
        val item = current.selected ?: return
        if (!current.canSave) return
        val receipt = NewReceipt(
            itemId = item.component.id,
            baseQty = current.baseQty,
            unitPrice = current.unitPrice,
            supplierPaid = current.supplierPaid,
        )
        mutableState.update { it.copy(isSaving = true, hasError = false) }
        viewModelScope.launch {
            operations.createReceipt(receipt)
                .onSuccess { navigator.back() }
                .onFailure { mutableState.update { it.copy(isSaving = false, hasError = true) } }
        }
    }

    private companion object {
        val StockKinds = setOf(ItemKind.Raw, ItemKind.Goods)
    }
}
