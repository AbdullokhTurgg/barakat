package kg.barakat.core.data.item

import kg.barakat.core.data.remote.toDecimal
import kg.barakat.core.model.BaseUnit
import kg.barakat.core.model.ItemKind
import kg.barakat.core.model.NewStockItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ItemInsertDto(
    @SerialName("business_id") val businessId: String,
    val name: String,
    val kind: String,
    @SerialName("base_unit") val baseUnit: String,
    @SerialName("purchase_unit_name") val purchaseUnitName: String,
    @SerialName("purchase_unit_size") val purchaseUnitSize: String,
    @SerialName("sale_unit_name") val saleUnitName: String,
    @SerialName("sale_unit_size") val saleUnitSize: String,
    @SerialName("retail_price") val retailPrice: String? = null,
)

@Serializable
internal data class ItemCostDto(
    @SerialName("item_id") val itemId: String,
    @SerialName("business_id") val businessId: String,
    @SerialName("last_purchase_price") val lastPurchasePrice: String,
)

@Serializable
internal data class IdDto(val id: String)

internal fun NewStockItem.toInsertDto(businessId: String): ItemInsertDto {
    val base = contentUnit.base
    return ItemInsertDto(
        businessId = businessId,
        name = name.trim(),
        kind = kind.dbValue,
        baseUnit = base.dbValue,
        purchaseUnitName = purchaseUnit.key,
        purchaseUnitSize = baseUnitsPerPurchaseUnit.toDecimal(),
        saleUnitName = base.saleUnitKey,
        saleUnitSize = base.saleUnitSize,
        retailPrice = retailPrice?.toDecimal(),
    )
}

internal val ItemKind.dbValue: String
    get() = when (this) {
        ItemKind.Goods -> "goods"
        ItemKind.Raw -> "raw"
        ItemKind.Product -> "product"
        ItemKind.Service -> "service"
    }

internal val BaseUnit.dbValue: String
    get() = when (this) {
        BaseUnit.Piece -> "pcs"
        BaseUnit.Gram -> "g"
        BaseUnit.Milliliter -> "ml"
    }

private val BaseUnit.saleUnitKey: String
    get() = when (this) {
        BaseUnit.Piece -> "pcs"
        BaseUnit.Gram -> "kg"
        BaseUnit.Milliliter -> "l"
    }

private val BaseUnit.saleUnitSize: String
    get() = if (this == BaseUnit.Piece) "1" else "1000"
