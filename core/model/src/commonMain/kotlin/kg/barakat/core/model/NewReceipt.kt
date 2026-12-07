package kg.barakat.core.model

data class NewReceipt(
    val itemId: String,
    val baseQty: Qty,
    val unitPrice: Money?,
    val supplierPaid: Boolean,
)
