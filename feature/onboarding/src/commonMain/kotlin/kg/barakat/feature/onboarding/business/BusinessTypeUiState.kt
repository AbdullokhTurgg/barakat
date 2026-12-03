package kg.barakat.feature.onboarding.business

import androidx.compose.runtime.Immutable
import kg.barakat.core.model.BusinessType

@Immutable
internal data class BusinessTypeUiState(
    val selected: BusinessType = BusinessType.Production,
    val isSaving: Boolean = false,
    val hasError: Boolean = false,
)

internal sealed interface BusinessTypeAction {
    data class Select(val type: BusinessType) : BusinessTypeAction
    data object Continue : BusinessTypeAction
    data object Back : BusinessTypeAction
}
