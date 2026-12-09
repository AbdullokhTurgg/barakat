package kg.barakat.core.data.operation

import kg.barakat.core.data.remote.DecimalString
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class StockRowDto(
    @SerialName("item_id") val itemId: String,
    @Serializable(DecimalString::class) val qty: String,
)

@Serializable
internal data class SaleSummaryDto(
    @Serializable(DecimalString::class)
    @SerialName("total_amount") val totalAmount: String,
    @Serializable(DecimalString::class)
    @SerialName("paid_amount") val paidAmount: String,
    @SerialName("operation_lines") val lines: List<Line>,
    val clients: ClientName? = null,
) {
    @Serializable
    data class ClientName(val name: String)

    @Serializable
    data class Line(
        @SerialName("item_id") val itemId: String,
        @Serializable(DecimalString::class) val qty: String,
        val items: Item,
    )

    @Serializable
    data class Item(val name: String, @SerialName("base_unit") val baseUnit: String)

    companion object {
        const val COLUMNS = "total_amount, paid_amount, clients(name), " +
            "operation_lines(item_id, qty, items(name, base_unit))"
    }
}

@Serializable
internal data class SaleItemDto(
    val id: String,
    val name: String,
    @SerialName("base_unit") val baseUnit: String,
    @Serializable(DecimalString::class)
    @SerialName("sale_unit_size") val saleUnitSize: String,
    @Serializable(DecimalString::class)
    @SerialName("retail_price") val retailPrice: String? = null,
    @Serializable(DecimalString::class)
    @SerialName("wholesale_price") val wholesalePrice: String? = null,
) {
    companion object {
        const val COLUMNS = "id, name, base_unit, sale_unit_size, retail_price, wholesale_price"
    }
}

@Serializable
internal data class ProductionItemDto(
    val id: String,
    val name: String,
    @SerialName("base_unit") val baseUnit: String,
    @Serializable(DecimalString::class)
    @SerialName("sale_unit_size") val saleUnitSize: String,
    @Serializable(DecimalString::class)
    @SerialName("recipe_yield") val recipeYield: String,
    @SerialName("recipe_lines") val recipe: List<Line>,
) {
    @Serializable
    data class Line(
        @SerialName("component_id") val componentId: String,
        @Serializable(DecimalString::class) val qty: String,
    )

    companion object {
        const val COLUMNS = "id, name, base_unit, sale_unit_size, recipe_yield, " +
            "recipe_lines!recipe_lines_item_id_fkey(component_id, qty)"
    }
}
