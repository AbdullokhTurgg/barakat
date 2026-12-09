package kg.barakat.feature.operations.production

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kg.barakat.core.common.format.formatAmount
import kg.barakat.core.data.membership.MembershipRepository
import kg.barakat.core.data.operation.OperationRepository
import kg.barakat.core.data.stock.StockRepository
import kg.barakat.core.model.NewProduction
import kg.barakat.core.model.ProductionItem
import kg.barakat.core.model.Qty
import kg.barakat.core.navigation.Navigator
import kg.barakat.core.navigation.OperationsRoute
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
internal class ProductionViewModel(
    @InjectedParam private val route: OperationsRoute.Production,
    private val operations: OperationRepository,
    private val stockRepository: StockRepository,
    private val memberships: MembershipRepository,
    private val navigator: Navigator,
) : ViewModel() {

    private val mutableState = MutableStateFlow(ProductionUiState())
    val state: StateFlow<ProductionUiState> = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            val items = async { operations.productionItems().getOrDefault(emptyList()) }
            val stock = async { stockRepository.stock().getOrDefault(emptyList()) }
            val author = memberships.current()?.displayName.orEmpty()
            val products = items.await()
            mutableState.update { state ->
                state.copy(
                    authorName = author,
                    items = products.toImmutableList(),
                    stock = stock.await().associateBy { it.itemId }.toImmutableMap(),
                    selected = products.firstOrNull { it.id == route.itemId }
                        ?: products.singleOrNull(),
                    isLoading = false,
                )
            }
        }
    }

    fun onAction(action: ProductionAction) {
        when (action) {
            is ProductionAction.Select -> mutableState.update { it.copy(selected = action.item) }
            ProductionAction.ChangeItem -> mutableState.update { it.copy(selected = null) }
            is ProductionAction.QuantityChanged -> mutableState.update {
                it.copy(quantity = action.value)
            }
            ProductionAction.Increment -> changeQuantity(Qty.of(1))
            ProductionAction.Decrement -> changeQuantity(Qty.of(-1))
            ProductionAction.Save -> save()
            ProductionAction.Back -> navigator.back()
        }
    }

    private fun changeQuantity(delta: Qty) {
        mutableState.update { state ->
            val next = maxOf(state.units + delta, Qty.Zero)
            state.copy(quantity = next.formatAmount(maxFractionDigits = 3))
        }
    }

    private fun save() {
        val current = state.value
        val item: ProductionItem = current.selected ?: return
        if (!current.canSave) return
        mutableState.update { it.copy(isSaving = true, hasError = false) }
        viewModelScope.launch {
            operations.createProduction(NewProduction(item.id, current.produced))
                .onSuccess { navigator.back() }
                .onFailure { mutableState.update { it.copy(isSaving = false, hasError = true) } }
        }
    }
}
