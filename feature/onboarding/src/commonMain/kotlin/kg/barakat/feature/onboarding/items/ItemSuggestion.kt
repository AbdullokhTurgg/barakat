package kg.barakat.feature.onboarding.items

import kg.barakat.core.model.BusinessType
import kg.barakat.core.model.MeasureUnit
import kg.barakat.core.model.PurchaseUnit.Preset
import kg.barakat.core.ui.item.ItemDraft

internal enum class ItemSuggestion(
    val businessType: BusinessType,
    val unit: Preset,
    val content: String,
    val contentUnit: MeasureUnit,
) {
    Flour(BusinessType.Production, Preset.Bag, "50", MeasureUnit.Kilogram),
    Yeast(BusinessType.Production, Preset.Pack, "500", MeasureUnit.Gram),
    Salt(BusinessType.Production, Preset.Bag, "25", MeasureUnit.Kilogram),
    Oil(BusinessType.Production, Preset.Bottle, "5", MeasureUnit.Liter),
    Sugar(BusinessType.Production, Preset.Bag, "50", MeasureUnit.Kilogram),
    Sesame(BusinessType.Production, Preset.Pack, "1", MeasureUnit.Kilogram),
    Bags(BusinessType.Production, Preset.Pack, "100", MeasureUnit.Piece),
    MotorOil(BusinessType.Service, Preset.Canister, "4", MeasureUnit.Liter),
    OilFilter(BusinessType.Service, Preset.Piece, "1", MeasureUnit.Piece),
    AirFilter(BusinessType.Service, Preset.Piece, "1", MeasureUnit.Piece),
    ;

    fun toDraft(name: String) = ItemDraft(
        name = name,
        preset = unit,
        content = content,
        contentUnit = contentUnit,
    )
}
