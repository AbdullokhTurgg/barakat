package kg.barakat.feature.onboarding.recipe

import kg.barakat.core.model.BaseUnit
import kg.barakat.core.model.Qty

internal fun Qty.stepUp(unit: BaseUnit): Qty = this + step(unit, this)

internal fun Qty.stepDown(unit: BaseUnit): Qty {
    val next = this - step(unit, this - Qty(1))
    return if (next.isPositive) next else Qty.Zero
}

private fun step(unit: BaseUnit, current: Qty): Qty = when {
    unit == BaseUnit.Piece -> Qty.of(1)
    current < Qty.of(10) -> Qty.of(1)
    current < Qty.of(100) -> Qty.of(5)
    current < Qty.of(1_000) -> Qty.of(10)
    else -> Qty.of(100)
}
