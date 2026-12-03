package kg.barakat.core.navigation

import kotlinx.serialization.Serializable

sealed interface StockRoute : Route {
    @Serializable data object Stock : StockRoute, TopLevelRoute
    @Serializable data class ItemCard(val itemId: String) : StockRoute
    @Serializable data class ItemEdit(val itemId: String? = null) : StockRoute
}
