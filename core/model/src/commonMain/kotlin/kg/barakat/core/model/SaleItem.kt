package kg.barakat.core.model

data class SaleItem(
    val id: String,
    val name: String,
    val baseUnit: BaseUnit,
    val saleUnitSize: Qty,
    val retailPrice: Money?,
    val wholesalePrice: Money?,
    val stock: Qty,
) {
    fun priceOf(type: PriceType): Money? = when (type) {
        PriceType.Retail -> retailPrice
        PriceType.Wholesale -> wholesalePrice ?: retailPrice
    }

    fun totalFor(saleUnits: Qty, type: PriceType): Money {
        val price = priceOf(type) ?: return Money.Zero
        return Money(price.tiyin * saleUnits.milli / Qty.MILLI_PER_UNIT)
    }

    fun toBaseUnits(saleUnits: Qty): Qty =
        Qty(saleUnits.milli * saleUnitSize.milli / Qty.MILLI_PER_UNIT)

    fun toSaleUnits(baseUnits: Qty): Qty =
        Qty(baseUnits.milli * Qty.MILLI_PER_UNIT / saleUnitSize.milli)
}
