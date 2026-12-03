package kg.barakat.feature.onboarding.items

import androidx.compose.runtime.Immutable
import kg.barakat.core.common.format.toMoneyOrNull
import kg.barakat.core.common.format.toQtyOrNull
import kg.barakat.core.model.ItemKind
import kg.barakat.core.model.MeasureUnit
import kg.barakat.core.model.NewStockItem
import kg.barakat.core.model.PurchaseUnit
import kg.barakat.core.model.Qty

@Immutable
internal data class ItemDraft(
    val name: String = "",
    val preset: PurchaseUnit.Preset? = PurchaseUnit.Preset.Bag,
    val customUnit: String = "",
    val content: String = "",
    val contentUnit: MeasureUnit = MeasureUnit.Kilogram,
    val price: String = "",
    val onHand: String = "",
    val salePrice: String = "",
) {
    val purchaseUnit: PurchaseUnit?
        get() = preset ?: customUnit.trim().takeIf(String::isNotEmpty)?.let(PurchaseUnit::Custom)

    fun toNewStockItem(kind: ItemKind, requireSalePrice: Boolean): NewStockItem? {
        val unit = purchaseUnit ?: return null
        val contentQty = content.toQtyOrNull()?.takeIf { it.isPositive } ?: return null
        val purchasePrice = price.toMoneyOrNull() ?: return null
        val retail = salePrice.toMoneyOrNull()
        if (name.isBlank() || requireSalePrice && retail == null) return null
        return NewStockItem(
            name = name.trim(),
            kind = kind,
            purchaseUnit = unit,
            contentPerUnit = contentQty,
            contentUnit = contentUnit,
            purchasePrice = purchasePrice,
            onHand = onHand.toQtyOrNull() ?: Qty.Zero,
            retailPrice = retail,
        )
    }
}
