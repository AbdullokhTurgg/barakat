package kg.barakat.feature.operations.sale

import androidx.compose.runtime.Composable
import kg.barakat.core.common.format.formatAmount
import kg.barakat.core.common.format.formatSom
import kg.barakat.core.model.BaseUnit
import kg.barakat.core.model.Money
import kg.barakat.core.model.SaleItem
import kg.barakat.feature.operations.resources.Res
import kg.barakat.feature.operations.resources.currency_amount
import kg.barakat.feature.operations.resources.unit_kg
import kg.barakat.feature.operations.resources.unit_l
import kg.barakat.feature.operations.resources.unit_pcs
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun saleUnitLabel(item: SaleItem): String = unitLabel(item.baseUnit)

@Composable
internal fun unitLabel(baseUnit: BaseUnit): String = stringResource(
    when (baseUnit) {
        BaseUnit.Piece -> Res.string.unit_pcs
        BaseUnit.Gram -> Res.string.unit_kg
        BaseUnit.Milliliter -> Res.string.unit_l
    },
)

@Composable
internal fun stockLabel(item: SaleItem): String =
    "${item.toSaleUnits(item.stock).formatAmount()} ${saleUnitLabel(item)}"

@Composable
internal fun moneyLabel(money: Money): String =
    stringResource(Res.string.currency_amount, money.formatSom())
