package kg.barakat.feature.onboarding.ready

import androidx.compose.runtime.Immutable
import kg.barakat.core.model.BusinessSummary

@Immutable
internal data class ReadyUiState(
    val businessName: String = "",
    val summary: BusinessSummary? = null,
)

internal sealed interface ReadyAction {
    data object FirstSale : ReadyAction
    data object Home : ReadyAction
}
