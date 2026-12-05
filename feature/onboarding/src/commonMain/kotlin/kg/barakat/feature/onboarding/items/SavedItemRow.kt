package kg.barakat.feature.onboarding.items

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kg.barakat.core.common.format.formatSom
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.component.IconBadge
import kg.barakat.core.designsystem.component.RowTone
import kg.barakat.core.designsystem.resources.Res as DesignRes
import kg.barakat.core.designsystem.resources.ic_package
import kg.barakat.core.model.NewStockItem
import kg.barakat.core.ui.item.measureAmount
import kg.barakat.core.ui.item.purchaseCount
import kg.barakat.core.ui.item.purchaseUnitName
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.currency_amount
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun SavedItemRow(item: NewStockItem, modifier: Modifier = Modifier) {
    val bold = Barakat.type.body.copy(fontWeight = FontWeight.SemiBold)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .padding(vertical = Barakat.spacing.s2),
    ) {
        IconBadge(icon = vectorResource(DesignRes.drawable.ic_package), tone = RowTone.Neutral)
        Column(Modifier.weight(1f)) {
            Text(text = item.name, style = bold, color = BarakatColors.Ink)
            Text(
                text = purchaseUnitName(item.purchaseUnit) + " · " +
                    measureAmount(item.contentPerUnit, item.contentUnit),
                style = Barakat.type.caption,
                color = BarakatColors.InkMuted,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = purchaseCount(item.purchaseUnit, item.onHand),
                style = bold,
                color = BarakatColors.Ink,
                textAlign = TextAlign.End,
            )
            Text(
                text = stringResource(Res.string.currency_amount, item.purchasePrice.formatSom()),
                style = Barakat.type.caption,
                color = BarakatColors.InkMuted,
            )
        }
    }
}
