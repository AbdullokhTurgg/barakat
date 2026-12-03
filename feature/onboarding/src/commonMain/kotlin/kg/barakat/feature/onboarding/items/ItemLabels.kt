package kg.barakat.feature.onboarding.items

import androidx.compose.runtime.Composable
import kg.barakat.core.common.format.formatAmount
import kg.barakat.core.model.BaseUnit
import kg.barakat.core.model.MeasureUnit
import kg.barakat.core.model.PurchaseUnit
import kg.barakat.core.model.Qty
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.count_bag
import kg.barakat.feature.onboarding.resources.count_bottle
import kg.barakat.feature.onboarding.resources.count_box
import kg.barakat.feature.onboarding.resources.count_canister
import kg.barakat.feature.onboarding.resources.count_crate
import kg.barakat.feature.onboarding.resources.count_pack
import kg.barakat.feature.onboarding.resources.count_piece
import kg.barakat.feature.onboarding.resources.measure_g
import kg.barakat.feature.onboarding.resources.measure_kg
import kg.barakat.feature.onboarding.resources.measure_l
import kg.barakat.feature.onboarding.resources.measure_ml
import kg.barakat.feature.onboarding.resources.measure_pcs
import kg.barakat.feature.onboarding.resources.suggest_air_filter
import kg.barakat.feature.onboarding.resources.suggest_bags
import kg.barakat.feature.onboarding.resources.suggest_flour
import kg.barakat.feature.onboarding.resources.suggest_motor_oil
import kg.barakat.feature.onboarding.resources.suggest_oil
import kg.barakat.feature.onboarding.resources.suggest_oil_filter
import kg.barakat.feature.onboarding.resources.suggest_salt
import kg.barakat.feature.onboarding.resources.suggest_sesame
import kg.barakat.feature.onboarding.resources.suggest_sugar
import kg.barakat.feature.onboarding.resources.suggest_yeast
import kg.barakat.feature.onboarding.resources.unit_bag
import kg.barakat.feature.onboarding.resources.unit_bottle
import kg.barakat.feature.onboarding.resources.unit_box
import kg.barakat.feature.onboarding.resources.unit_canister
import kg.barakat.feature.onboarding.resources.unit_crate
import kg.barakat.feature.onboarding.resources.unit_pack
import kg.barakat.feature.onboarding.resources.unit_piece
import org.jetbrains.compose.resources.PluralStringResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

internal val PurchaseUnit.Preset.title: StringResource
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

internal val MeasureUnit.title: StringResource
    get() = when (this) {
        MeasureUnit.Kilogram -> Res.string.measure_kg
        MeasureUnit.Gram -> Res.string.measure_g
        MeasureUnit.Liter -> Res.string.measure_l
        MeasureUnit.Milliliter -> Res.string.measure_ml
        MeasureUnit.Piece -> Res.string.measure_pcs
    }

internal val ItemSuggestion.title: StringResource
    get() = when (this) {
        ItemSuggestion.Flour -> Res.string.suggest_flour
        ItemSuggestion.Yeast -> Res.string.suggest_yeast
        ItemSuggestion.Salt -> Res.string.suggest_salt
        ItemSuggestion.Oil -> Res.string.suggest_oil
        ItemSuggestion.Sugar -> Res.string.suggest_sugar
        ItemSuggestion.Sesame -> Res.string.suggest_sesame
        ItemSuggestion.Bags -> Res.string.suggest_bags
        ItemSuggestion.MotorOil -> Res.string.suggest_motor_oil
        ItemSuggestion.OilFilter -> Res.string.suggest_oil_filter
        ItemSuggestion.AirFilter -> Res.string.suggest_air_filter
    }

@Composable
internal fun purchaseUnitName(unit: PurchaseUnit): String = when (unit) {
    is PurchaseUnit.Preset -> stringResource(unit.title).lowercase()
    is PurchaseUnit.Custom -> unit.name
}

@Composable
internal fun purchaseCount(unit: PurchaseUnit, qty: Qty): String {
    val amount = qty.formatAmount()
    return when (unit) {
        is PurchaseUnit.Preset -> pluralStringResource(unit.count, qty.pluralQuantity, amount)
        is PurchaseUnit.Custom -> "$amount × ${unit.name}"
    }
}

@Composable
internal fun measureAmount(qty: Qty, unit: MeasureUnit): String =
    "${qty.formatAmount()} ${stringResource(unit.title)}"

private val Qty.pluralQuantity: Int
    get() = when {
        milli % Qty.MILLI_PER_UNIT != 0L -> FRACTION_PLURAL_QUANTITY
        else -> (milli / Qty.MILLI_PER_UNIT).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    }

private const val FRACTION_PLURAL_QUANTITY = 2

@Composable
internal fun baseAmount(qty: Qty, unit: BaseUnit): String {
    val (value, measure) = when {
        unit == BaseUnit.Gram && qty >= OneThousand -> qty.inThousands() to MeasureUnit.Kilogram
        unit == BaseUnit.Gram -> qty to MeasureUnit.Gram
        unit == BaseUnit.Milliliter && qty >= OneThousand -> qty.inThousands() to MeasureUnit.Liter
        unit == BaseUnit.Milliliter -> qty to MeasureUnit.Milliliter
        else -> qty to MeasureUnit.Piece
    }
    return measureAmount(value, measure)
}

private val OneThousand = Qty.of(1_000)

private fun Qty.inThousands() = Qty(milli / 1_000)
