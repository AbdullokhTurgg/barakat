package kg.barakat.feature.operations.sale

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kg.barakat.core.common.format.formatAmount
import kg.barakat.core.common.time.businessToday
import kg.barakat.core.data.client.ClientRepository
import kg.barakat.core.data.membership.MembershipRepository
import kg.barakat.core.data.operation.OperationRepository
import kg.barakat.core.model.BusinessType
import kg.barakat.core.model.NewSale
import kg.barakat.core.model.OperationError
import kg.barakat.core.model.OperationException
import kg.barakat.core.model.Qty
import kg.barakat.core.navigation.DebtsRoute
import kg.barakat.core.navigation.Navigator
import kg.barakat.core.navigation.OperationsRoute
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
internal class SaleViewModel(
    @InjectedParam private val route: OperationsRoute.Sale,
    private val operations: OperationRepository,
    private val memberships: MembershipRepository,
    private val clients: ClientRepository,
    private val navigator: Navigator,
) : ViewModel() {

    private val mutableState = MutableStateFlow(SaleUiState())
    val state: StateFlow<SaleUiState> = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            val items = operations.saleItems().getOrDefault(emptyList())
            val isProduction = memberships.current()?.businessType == BusinessType.Production
            mutableState.update { state ->
                state.copy(
                    items = items.toImmutableList(),
                    selected = items.firstOrNull { it.id == route.itemId },
                    isLoading = false,
                    canRecordProduction = isProduction,
                )
            }
        }
        viewModelScope.launch {
            val list = clients.clients().getOrDefault(emptyList())
            mutableState.update { state ->
                state.copy(
                    clients = list.toImmutableList(),
                    client = list.firstOrNull { it.id == route.clientId },
                    payMode = if (route.clientId != null) PayMode.Credit else state.payMode,
                )
            }
        }
        viewModelScope.launch {
            clients.created.collect { created ->
                mutableState.update { state ->
                    state.copy(
                        clients = (state.clients + created).sortedBy { it.name }.toImmutableList(),
                        client = created,
                        isClientSheetOpen = false,
                    )
                }
            }
        }
    }

    fun onAction(action: SaleAction) {
        when (action) {
            is SaleAction.Select -> mutableState.update { it.copy(selected = action.item) }
            SaleAction.ChangeItem -> mutableState.update { it.copy(selected = null) }
            is SaleAction.PriceTypeChanged -> mutableState.update {
                it.copy(priceType = action.type)
            }
            is SaleAction.QuantityChanged -> mutableState.update {
                it.copy(quantity = action.value)
            }
            SaleAction.Increment -> changeQuantity(Qty.of(1))
            SaleAction.Decrement -> changeQuantity(Qty.of(-1))
            SaleAction.Save -> save()
            SaleAction.SellAvailable -> sellAvailable()
            SaleAction.RecordProduction -> recordProduction()
            SaleAction.DismissNotEnough -> mutableState.update { it.copy(notEnoughStock = null) }
            is SaleAction.PayModeChanged -> changePayMode(action.mode)
            SaleAction.OpenClients -> mutableState.update { it.copy(isClientSheetOpen = true) }
            SaleAction.CloseClients -> mutableState.update {
                it.copy(isClientSheetOpen = false, clientQuery = "")
            }
            is SaleAction.ClientQueryChanged -> mutableState.update {
                it.copy(clientQuery = action.value)
            }
            is SaleAction.ClientSelected -> mutableState.update {
                it.copy(client = action.client, isClientSheetOpen = false, clientQuery = "")
            }
            SaleAction.NewClient -> navigator.navigate(DebtsRoute.NewClient)
            is SaleAction.DueDateChanged -> mutableState.update { it.copy(dueDate = action.date) }
            is SaleAction.PaidNowChanged -> mutableState.update { it.copy(paidNow = action.value) }
            SaleAction.Back -> navigator.back()
        }
    }

    private fun changePayMode(mode: PayMode) {
        mutableState.update { state ->
            val dueDate = state.dueDate ?: businessToday().plus(DefaultDueDays, DateTimeUnit.DAY)
            state.copy(
                payMode = mode,
                dueDate = if (mode == PayMode.Paid) state.dueDate else dueDate,
                isClientSheetOpen = mode != PayMode.Paid && state.client == null,
            )
        }
    }

    private fun changeQuantity(delta: Qty) {
        mutableState.update { state ->
            val next = maxOf(state.saleUnits + delta, Qty.Zero)
            state.copy(quantity = next.formatAmount(maxFractionDigits = 3))
        }
    }

    private fun save() {
        val current = state.value
        val item = current.selected ?: return
        if (!current.canSave) return
        val payment = current.payment ?: return
        val baseQty = item.toBaseUnits(current.saleUnits)
        mutableState.update { it.copy(isSaving = true, hasError = false) }
        viewModelScope.launch {
            operations.createSale(NewSale(item.id, baseQty, current.priceType, payment))
                .onSuccess { navigator.replaceTop(OperationsRoute.SaleDone(it)) }
                .onFailure(::onSaveFailed)
        }
    }

    private fun onSaveFailed(error: Throwable) {
        val reason = (error as? OperationException)?.error
        mutableState.update {
            it.copy(
                isSaving = false,
                hasError = reason !is OperationError.NotEnoughStock,
                notEnoughStock = (reason as? OperationError.NotEnoughStock)?.stock,
            )
        }
    }

    private fun sellAvailable() {
        val current = state.value
        val item = current.selected ?: return
        val stock = current.notEnoughStock?.takeIf { it.isPositive } ?: return
        mutableState.update {
            it.copy(
                quantity = item.toSaleUnits(stock).formatAmount(maxFractionDigits = 3),
                notEnoughStock = null,
            )
        }
        save()
    }

    private fun recordProduction() {
        val itemId = state.value.selected?.id
        mutableState.update { it.copy(notEnoughStock = null) }
        navigator.navigate(OperationsRoute.Production(itemId))
    }

    private companion object {
        const val DefaultDueDays = 7
    }
}
