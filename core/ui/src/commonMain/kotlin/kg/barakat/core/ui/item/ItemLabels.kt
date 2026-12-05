package kg.barakat.core.ui.item

import androidx.compose.runtime.Composable
import kg.barakat.core.common.format.formatAmount
import kg.barakat.core.model.MeasureUnit
import kg.barakat.core.model.PurchaseUnit
import kg.barakat.core.model.Qty
import kg.barakat.core.ui.resources.Res
import kg.barakat.core.ui.resources.count_bag
import kg.barakat.core.ui.resources.count_bottle
import kg.barakat.core.ui.resources.count_box
import kg.barakat.core.ui.resources.count_canister
import kg.barakat.core.ui.resources.count_crate
import kg.barakat.core.ui.resources.count_pack
import kg.barakat.core.ui.resources.count_piece
import kg.barakat.core.ui.resources.measure_g
import kg.barakat.core.ui.resources.measure_kg
import kg.barakat.core.ui.resources.measure_l
import kg.barakat.core.ui.resources.measure_ml
import kg.barakat.core.ui.resources.measure_pcs
import kg.barakat.core.ui.resources.unit_bag
import kg.barakat.core.ui.resources.unit_bottle
import kg.barakat.core.ui.resources.unit_box
import kg.barakat.core.ui.resources.unit_canister
import kg.barakat.core.ui.resources.unit_crate
import kg.barakat.core.ui.resources.unit_pack
import kg.barakat.core.ui.resources.unit_piece
import org.jetbrains.compose.resources.PluralStringResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

val PurchaseUnit.Preset.title: StringResource
    get() = when (this) {
        PurchaseUnit.Preset.Bag -> Res.string.unit_bag
        PurchaseUnit.Preset.Pack -> Res.string.unit_pack
        PurchaseUnit.Preset.Box -> Res.string.unit_box
        PurchaseUnit.Preset.Canister -> Res.string.unit_canister
        PurchaseUnit.Preset.Crate -> Res.string.unit_crate
        PurchaseUnit.Preset.Bottle -> Res.string.unit_bottle
        PurchaseUnit.Preset.Piece -> Res.string.unit_piece
    }

private val PurchaseUnit.Preset.count: PluralStringResource
    get() = when (this) {
        PurchaseUnit.Preset.Bag -> Res.plurals.count_bag
        PurchaseUnit.Preset.Pack -> Res.plurals.count_pack
        PurchaseUnit.Preset.Box -> Res.plurals.count_box
        PurchaseUnit.Preset.Canister -> Res.plurals.count_canister
        PurchaseUnit.Preset.Crate -> Res.plurals.count_crate
        PurchaseUnit.Preset.Bottle -> Res.plurals.count_bottle
        PurchaseUnit.Preset.Piece -> Res.plurals.count_piece
    }

val MeasureUnit.title: StringResource
    get() = when (this) {
        MeasureUnit.Kilogram -> Res.string.measure_kg
        MeasureUnit.Gram -> Res.string.measure_g
        MeasureUnit.Liter -> Res.string.measure_l
        MeasureUnit.Milliliter -> Res.string.measure_ml
        MeasureUnit.Piece -> Res.string.measure_pcs
    }

@Composable
fun purchaseUnitName(unit: PurchaseUnit): String = when (unit) {
    is PurchaseUnit.Preset -> stringResource(unit.title).lowercase()
    is PurchaseUnit.Custom -> unit.name
}

@Composable
fun purchaseCount(unit: PurchaseUnit, qty: Qty): String {
    val amount = qty.formatAmount()
    return when (unit) {
        is PurchaseUnit.Preset -> pluralStringResource(unit.count, qty.pluralQuantity, amount)
        is PurchaseUnit.Custom -> "$amount × ${unit.name}"
    }
}

@Composable
fun measureAmount(qty: Qty, unit: MeasureUnit): String =
    "${qty.formatAmount()} ${stringResource(unit.title)}"

private val Qty.pluralQuantity: Int
    get() = when {
        milli % Qty.MILLI_PER_UNIT != 0L -> FRACTION_PLURAL_QUANTITY
        else -> (milli / Qty.MILLI_PER_UNIT).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    }

private const val FRACTION_PLURAL_QUANTITY = 2
