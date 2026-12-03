package kg.barakat.feature.onboarding.ready

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kg.barakat.core.data.business.BusinessRepository
import kg.barakat.core.data.membership.MembershipRepository
import kg.barakat.core.model.BusinessType
import kg.barakat.core.navigation.HomeRoute
import kg.barakat.core.navigation.Navigator
import kg.barakat.core.navigation.OperationsRoute
import kg.barakat.core.navigation.Route
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
internal class ReadyViewModel(
    private val businesses: BusinessRepository,
    private val memberships: MembershipRepository,
    private val navigator: Navigator,
) : ViewModel() {

    private val mutableState = MutableStateFlow(ReadyUiState())
    val state: StateFlow<ReadyUiState> = mutableState.asStateFlow()

    private var home: Route = HomeRoute.OwnerHome

    init {
        viewModelScope.launch {
            val membership = memberships.current()
            if (membership?.businessType == BusinessType.Trade) home = HomeRoute.TraderHome
            val summary = businesses.summary().getOrNull()
            mutableState.update {
                it.copy(businessName = membership?.businessName.orEmpty(), summary = summary)
            }
        }
    }

    fun onAction(action: ReadyAction) {
        navigator.resetTo(home)
        if (action == ReadyAction.FirstSale) navigator.navigate(OperationsRoute.Sale())
    }
}
