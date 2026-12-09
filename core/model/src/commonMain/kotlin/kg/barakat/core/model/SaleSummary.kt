package kg.barakat.core.model

data class SaleSummary(
    val itemName: String,
    val baseUnit: BaseUnit,
    val qty: Qty,
    val total: Money,
    val paid: Money,
    val clientName: String?,
    val stockAfter: Qty,
) {
    val stockBefore: Qty get() = stockAfter + qty

    val debt: Money get() = total - paid
}
