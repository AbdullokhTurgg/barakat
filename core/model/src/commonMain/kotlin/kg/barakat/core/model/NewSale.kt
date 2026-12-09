package kg.barakat.core.model

data class NewSale(
    val itemId: String,
    val baseQty: Qty,
    val priceType: PriceType,
    val payment: SalePayment = SalePayment.Paid,
)

sealed interface OperationError {
    data class NotEnoughStock(val stock: Qty) : OperationError
    data object Network : OperationError
    data object Other : OperationError
}

class OperationException(val error: OperationError) : Exception(error.toString())
