package kg.barakat.feature.home.owner

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kg.barakat.core.common.format.formatSom
import kg.barakat.core.designsystem.component.HeroAmount
import kg.barakat.core.designsystem.component.HeroCell
import kg.barakat.core.designsystem.component.Pill
import kg.barakat.core.designsystem.component.PillTone
import kg.barakat.core.model.DaySummary
import kg.barakat.feature.home.resources.Res
import kg.barakat.feature.home.resources.currency
import kg.barakat.feature.home.resources.home_cost
import kg.barakat.feature.home.resources.home_expenses
import kg.barakat.feature.home.resources.home_profit_today
import kg.barakat.feature.home.resources.home_revenue
import kg.barakat.feature.home.resources.home_vs_yesterday
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ProfitHero(
    summary: DaySummary,
    changePercent: Long?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    HeroAmount(
        label = stringResource(Res.string.home_profit_today),
        amount = summary.netProfit.formatSom(),
        currency = stringResource(Res.string.currency),
        cells = persistentListOf(
            HeroCell(stringResource(Res.string.home_revenue), summary.revenue.formatSom()),
            HeroCell(stringResource(Res.string.home_cost), (-summary.costOfSales).formatSom()),
            HeroCell(stringResource(Res.string.home_expenses), (-summary.expenses).formatSom()),
        ),
        badge = changePercent?.let { percent ->
            {
                Pill(
                    text = stringResource(Res.string.home_vs_yesterday, percent.signedPercent()),
                    tone = PillTone.Gold,
                )
            }
        },
        onClick = onClick,
        modifier = modifier,
    )
}

private fun Long.signedPercent(): String = when {
    this > 0 -> "+$this%"
    this < 0 -> "\u2212${-this}%"
    else -> "0%"
}
