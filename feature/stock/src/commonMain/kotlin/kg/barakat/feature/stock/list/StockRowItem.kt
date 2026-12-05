package kg.barakat.feature.stock.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.component.Pill
import kg.barakat.core.designsystem.component.PillTone
import kg.barakat.core.designsystem.component.StockBar
import kg.barakat.core.designsystem.format.qtyText
import kg.barakat.core.model.StockRow
import kg.barakat.feature.stock.resources.Res
import kg.barakat.feature.stock.resources.stock_days_left
import kg.barakat.feature.stock.resources.stock_low
import kg.barakat.feature.stock.resources.stock_use
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun StockRowItem(row: StockRow, onClick: () -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s2),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = Barakat.spacing.s3),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s2),
        ) {
            Text(
                text = row.name,
                style = Barakat.type.body.copy(fontWeight = FontWeight.SemiBold),
                color = BarakatColors.Ink,
                modifier = Modifier.weight(1f),
            )
            if (row.isLow) Pill(text = stringResource(Res.string.stock_low), tone = PillTone.Gold)
            Text(
                text = qtyText(row.qty, row.baseUnit),
                style = Barakat.type.body.copy(fontWeight = FontWeight.Bold),
                color = BarakatColors.Ink,
            )
        }
        forecast(row)?.let {
            Text(text = it, style = Barakat.type.caption, color = BarakatColors.InkMuted)
        }
        row.minStock?.takeIf { it.isPositive }?.let { min ->
            StockBar(fraction = row.qty.milli.toFloat() / (min.milli * 2), low = row.isLow)
        }
    }
}

@Composable
private fun forecast(row: StockRow): String? {
    val days = row.daysLeft ?: return null
    val use = row.dailyUse ?: return null
    return pluralStringResource(Res.plurals.stock_days_left, days, days) + " · " +
        stringResource(Res.string.stock_use, qtyText(use, row.baseUnit))
}
