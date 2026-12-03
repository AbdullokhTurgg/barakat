package kg.barakat.feature.onboarding.business

import androidx.compose.runtime.Immutable

@Immutable
internal data class BusinessNameUiState(
    val name: String = "",
    val city: String = "",
) {
    val canContinue: Boolean get() = name.isNotBlank()
}

internal sealed interface BusinessNameAction {
    data class NameChanged(val value: String) : BusinessNameAction
    data class CityChanged(val value: String) : BusinessNameAction
    data class Continue(val defaultCity: String) : BusinessNameAction
}
