package kg.barakat.core.data.item

import kg.barakat.core.data.remote.DecimalString
import kg.barakat.core.data.remote.toMoney
import kg.barakat.core.data.remote.toQty
import kg.barakat.core.model.BaseUnit
import kg.barakat.core.model.PurchaseUnit
import kg.barakat.core.model.StockComponent
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ComponentDto(
    val id: String,
    val name: String,
    @SerialName("base_unit") val baseUnit: String,
    @SerialName("purchase_unit_name") val purchaseUnitName: String? = null,
    @Serializable(DecimalString::class)
    @SerialName("purchase_unit_size") val purchaseUnitSize: String? = null,
    @SerialName("item_costs") val cost: CostDto? = null,
) {
    @Serializable
    data class CostDto(
        @Serializable(DecimalString::class)
        @SerialName("last_purchase_price") val lastPurchasePrice: String? = null,
    )

    fun toComponent() = StockComponent(
        id = id,
        name = name,
        baseUnit = BaseUnit.entries.first { it.dbValue == baseUnit },
        purchaseUnit = purchaseUnitName?.let(PurchaseUnit::fromKey),
        baseUnitsPerPurchaseUnit = purchaseUnitSize?.toQty(),
        purchasePrice = cost?.lastPurchasePrice?.toMoney(),
    )

    companion object {
        const val COLUMNS = "id, name, base_unit, purchase_unit_name, purchase_unit_size, " +
            "item_costs(last_purchase_price)"
    }
}

@Serializable
internal data class RecipeItemInsertDto(
    @SerialName("business_id") val businessId: String,
    val name: String,
    val kind: String,
    @SerialName("base_unit") val baseUnit: String = "pcs",
    @SerialName("sale_unit_name") val saleUnitName: String = "pcs",
    @SerialName("sale_unit_size") val saleUnitSize: String = "1",
    @SerialName("retail_price") val retailPrice: String? = null,
)

@Serializable
internal data class RecipeLineDto(
    @SerialName("business_id") val businessId: String,
    @SerialName("item_id") val itemId: String,
    @SerialName("component_id") val componentId: String,
    val qty: String,
)
