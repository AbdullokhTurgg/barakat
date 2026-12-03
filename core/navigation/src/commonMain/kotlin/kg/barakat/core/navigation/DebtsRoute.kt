package kg.barakat.core.navigation

import kotlinx.serialization.Serializable

sealed interface DebtsRoute : Route {
    @Serializable data object Debtors : DebtsRoute, TopLevelRoute
    @Serializable data class DebtorCard(val clientId: String) : DebtsRoute
    @Serializable data class Repayment(val clientId: String) : DebtsRoute
    @Serializable data object NewClient : DebtsRoute
}
