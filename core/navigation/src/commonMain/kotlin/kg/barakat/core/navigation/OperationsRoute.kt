package kg.barakat.core.navigation

import kotlinx.serialization.Serializable

sealed interface OperationsRoute : Route {
    @Serializable
    data class Sale(
        val itemId: String? = null,
        val clientId: String? = null,
    ) : OperationsRoute

    @Serializable data class SaleDone(val operationId: String) : OperationsRoute
    @Serializable data class NotEnough(val itemId: String, val requestedQty: Long) : OperationsRoute
    @Serializable data class Production(val itemId: String? = null) : OperationsRoute
    @Serializable data class ServiceSale(val serviceId: String? = null) : OperationsRoute
    @Serializable data class Receipt(val itemId: String? = null) : OperationsRoute
    @Serializable data class WriteOff(val itemId: String? = null) : OperationsRoute
    @Serializable data object Inventory : OperationsRoute
    @Serializable data class DeleteOperation(val operationId: String) : OperationsRoute
}
