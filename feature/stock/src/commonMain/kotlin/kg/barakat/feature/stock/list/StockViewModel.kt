package kg.barakat.feature.stock.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kg.barakat.core.data.stock.StockRepository
import kg.barakat.core.navigation.Navigator
import kg.barakat.core.navigation.OperationsRoute
import kg.barakat.core.navigation.StockRoute
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
internal class StockViewModel(
    private val stock: StockRepository,
    private val navigator: Navigator,
) : ViewModel() {

    private val mutableState = MutableStateFlow(StockUiState())
    val state: StateFlow<StockUiState> = mutableState.asStateFlow()

    fun onAction(action: StockAction) {
        when (action) {
            StockAction.Refresh -> refresh()
            is StockAction.QueryChanged -> mutableState.update { it.copy(query = action.value) }
            is StockAction.FilterChanged -> mutableState.update { it.copy(filter = action.filter) }
            is StockAction.Open -> navigator.navigate(StockRoute.ItemCard(action.itemId))
            StockAction.Add -> navigator.navigate(StockRoute.ItemEdit())
            StockAction.Receipt -> navigator.navigate(OperationsRoute.Receipt())
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            stock.stock()
                .onSuccess { rows ->
                    mutableState.update {
                        it.copy(rows = rows.toImmutableList(), isLoading = false, hasError = false)
                    }
                }
                .onFailure { mutableState.update { it.copy(isLoading = false, hasError = true) } }
        }
    }
}
