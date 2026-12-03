package kg.barakat.core.navigation

import kotlinx.serialization.Serializable

sealed interface HomeRoute : Route {
    @Serializable data object OwnerHome : HomeRoute, TopLevelRoute
    @Serializable data object TraderHome : HomeRoute, TopLevelRoute
    @Serializable data object WorkerHome : HomeRoute, TopLevelRoute
    @Serializable data object ProfitBreakdown : HomeRoute
    @Serializable data object Operations : HomeRoute
}
