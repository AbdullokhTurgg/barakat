package kg.barakat.core.model

data class NewStockItem(
    val name: String,
    val kind: ItemKind,
    val purchaseUnit: PurchaseUnit,
    val contentPerUnit: Qty,
    val contentUnit: MeasureUnit,
    val purchasePrice: Money,
    val onHand: Qty,
    val retailPrice: Money? = null,
) {
    val baseUnitsPerPurchaseUnit: Qty
        get() = contentPerUnit * contentUnit.baseFactor

    val onHandInBaseUnits: Qty
        get() = Qty(onHand.milli * baseUnitsPerPurchaseUnit.milli / Qty.MILLI_PER_UNIT)
}
