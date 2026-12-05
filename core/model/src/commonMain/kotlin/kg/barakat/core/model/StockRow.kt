package kg.barakat.core.model

data class StockRow(
    val itemId: String,
    val name: String,
    val kind: ItemKind,
    val baseUnit: BaseUnit,
    val qty: Qty,
    val minStock: Qty?,
    val isLow: Boolean,
    val dailyUse: Qty?,
    val daysLeft: Int?,
)
