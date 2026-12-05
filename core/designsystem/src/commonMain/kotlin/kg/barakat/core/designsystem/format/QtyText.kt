package kg.barakat.core.designsystem.format

import androidx.compose.runtime.Composable
import kg.barakat.core.common.format.formatAmount
import kg.barakat.core.designsystem.resources.Res
import kg.barakat.core.designsystem.resources.unit_g
import kg.barakat.core.designsystem.resources.unit_kg
import kg.barakat.core.designsystem.resources.unit_l
import kg.barakat.core.designsystem.resources.unit_ml
import kg.barakat.core.designsystem.resources.unit_pcs
import kg.barakat.core.model.BaseUnit
import kg.barakat.core.model.Qty
import org.jetbrains.compose.resources.stringResource

private val OneThousand = Qty.of(1_000)

@Composable
fun qtyText(qty: Qty, unit: BaseUnit): String {
    val large = qty >= OneThousand || -qty.milli >= OneThousand.milli
    val (value, label) = when (unit) {
        BaseUnit.Piece -> qty to Res.string.unit_pcs
        BaseUnit.Gram ->
            if (large) qty.inThousands() to Res.string.unit_kg else qty to Res.string.unit_g
        BaseUnit.Milliliter ->
            if (large) qty.inThousands() to Res.string.unit_l else qty to Res.string.unit_ml
    }
    return "${value.formatAmount()} ${stringResource(label)}"
}

private fun Qty.inThousands() = Qty(milli / 1_000)
