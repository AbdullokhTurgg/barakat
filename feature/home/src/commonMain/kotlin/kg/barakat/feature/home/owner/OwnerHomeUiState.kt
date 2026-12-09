package kg.barakat.feature.home.owner

import androidx.compose.runtime.Immutable
import kg.barakat.core.model.DaySummary
import kotlinx.datetime.LocalDate

@Immutable
internal data class OwnerHomeUiState(
    val businessName: String = "",
    val ownerName: String = "",
    val today: LocalDate? = null,
    val summary: DaySummary? = null,
    val changeVsYesterdayPercent: Long? = null,
    val canProduce: Boolean = false,
    val hasError: Boolean = false,
)

internal sealed interface OwnerHomeAction {
    data object Refresh : OwnerHomeAction
    data object ProfitDetails : OwnerHomeAction
    data object NewSale : OwnerHomeAction
    data object Production : OwnerHomeAction
    data object Settings : OwnerHomeAction
}
