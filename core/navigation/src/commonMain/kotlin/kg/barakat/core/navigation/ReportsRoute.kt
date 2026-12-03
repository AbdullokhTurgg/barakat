package kg.barakat.core.navigation

import kotlinx.serialization.Serializable

sealed interface ReportsRoute : Route {
    @Serializable data object Reports : ReportsRoute, TopLevelRoute
    @Serializable data object Expenses : ReportsRoute
}
