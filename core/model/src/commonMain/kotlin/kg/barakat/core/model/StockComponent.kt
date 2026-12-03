package kg.barakat.core.model

data class StockComponent(
    val id: String,
    val name: String,
    val baseUnit: BaseUnit,
    val purchaseUnit: PurchaseUnit?,
    val baseUnitsPerPurchaseUnit: Qty?,
    val purchasePrice: Money?,
) {
    fun costOf(qty: Qty): Money {
        val price = purchasePrice ?: return Money.Zero
        val perUnit = baseUnitsPerPurchaseUnit?.takeIf { it.isPositive } ?: return Money.Zero
        return Money(price.tiyin * qty.milli / perUnit.milli)
    }
}
