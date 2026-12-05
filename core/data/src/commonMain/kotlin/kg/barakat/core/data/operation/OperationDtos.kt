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
