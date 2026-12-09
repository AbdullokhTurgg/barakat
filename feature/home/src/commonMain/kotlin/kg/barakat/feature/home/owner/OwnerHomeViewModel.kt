package kg.barakat.feature.home.owner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kg.barakat.core.common.time.businessToday
import kg.barakat.core.data.membership.MembershipRepository
import kg.barakat.core.model.BusinessType
import kg.barakat.core.data.report.ReportRepository
import kg.barakat.core.model.Money
import kg.barakat.core.navigation.HomeRoute
import kg.barakat.core.navigation.Navigator
import kg.barakat.core.navigation.OperationsRoute
import kg.barakat.core.navigation.SettingsRoute
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.minus
import org.koin.core.annotation.KoinViewModel
import kotlin.math.abs

@KoinViewModel
internal class OwnerHomeViewModel(
    private val reports: ReportRepository,
    private val memberships: MembershipRepository,
    private val navigator: Navigator,
) : ViewModel() {

    private val mutableState = MutableStateFlow(OwnerHomeUiState())
    val state: StateFlow<OwnerHomeUiState> = mutableState.asStateFlow()

    fun onAction(action: OwnerHomeAction) {
        when (action) {
            OwnerHomeAction.Refresh -> refresh()
            OwnerHomeAction.ProfitDetails -> navigator.navigate(HomeRoute.ProfitBreakdown)
            OwnerHomeAction.NewSale -> navigator.navigate(OperationsRoute.Sale())
            OwnerHomeAction.Production -> navigator.navigate(OperationsRoute.Production())
            OwnerHomeAction.Settings -> navigator.navigate(SettingsRoute.Settings)
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            val today = businessToday()
            val membership = memberships.current()
            val todaySummary = async { reports.daySummary(today) }
            val yesterdaySummary = async { reports.daySummary(today.minus(DatePeriod(days = 1))) }
            val summary = todaySummary.await().getOrNull()
            val yesterday = yesterdaySummary.await().getOrNull()
            mutableState.update {
                it.copy(
                    businessName = membership?.businessName.orEmpty(),
                    ownerName = membership?.displayName.orEmpty(),
                    canProduce = membership?.businessType == BusinessType.Production,
                    today = today,
                    summary = summary ?: it.summary,
                    changeVsYesterdayPercent = percentChange(
                        today = summary?.netProfit,
                        yesterday = yesterday?.netProfit,
                    ),
                    hasError = summary == null,
                )
            }
        }
    }

    private fun percentChange(today: Money?, yesterday: Money?): Long? {
        if (today == null || yesterday == null || yesterday.tiyin == 0L) return null
        return (today.tiyin - yesterday.tiyin) * PERCENT / abs(yesterday.tiyin)
    }

    private companion object {
        const val PERCENT = 100L
    }
}
