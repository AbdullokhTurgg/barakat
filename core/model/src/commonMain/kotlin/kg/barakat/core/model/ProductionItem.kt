package kg.barakat.core.model

data class ProductionItem(
    val id: String,
    val name: String,
    val baseUnit: BaseUnit,
    val saleUnitSize: Qty,
    val recipeYield: Qty,
    val recipe: List<RecipeLine>,
) {
    fun toBaseUnits(saleUnits: Qty): Qty =
        Qty(saleUnits.milli * saleUnitSize.milli / Qty.MILLI_PER_UNIT)

    fun consumption(line: RecipeLine, produced: Qty): Qty =
        Qty(line.qty.milli * produced.milli / recipeYield.milli)
}

data class NewProduction(val itemId: String, val baseQty: Qty)
