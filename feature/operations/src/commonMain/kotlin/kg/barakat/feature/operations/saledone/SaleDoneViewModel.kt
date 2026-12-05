package kg.barakat.feature.operations.saledone

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kg.barakat.core.data.operation.OperationRepository
import kg.barakat.core.model.SaleSummary
import kg.barakat.core.navigation.Navigator
import kg.barakat.core.navigation.OperationsRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.core.annotation.InjectedParam
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
internal class SaleDoneViewModel(
    @InjectedParam route: OperationsRoute.SaleDone,
    operations: OperationRepository,
    private val navigator: Navigator,
) : ViewModel() {

    private val mutableSummary = MutableStateFlow<SaleSummary?>(null)
    val summary: StateFlow<SaleSummary?> = mutableSummary.asStateFlow()

    init {
        viewModelScope.launch {
            mutableSummary.value = operations.saleSummary(route.operationId).getOrNull()
        }
    }

    fun onMoreSales() = navigator.replaceTop(OperationsRoute.Sale())

    fun onHome() = navigator.back()
}
