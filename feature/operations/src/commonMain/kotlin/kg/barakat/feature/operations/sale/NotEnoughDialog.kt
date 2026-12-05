package kg.barakat.feature.operations.sale

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import kg.barakat.core.common.format.formatAmount
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.BarakatButtonStyle
import kg.barakat.core.model.Qty
import kg.barakat.core.model.SaleItem
import kg.barakat.feature.operations.resources.Res
import kg.barakat.feature.operations.resources.cancel
import kg.barakat.feature.operations.resources.not_enough_production
import kg.barakat.feature.operations.resources.not_enough_sell
import kg.barakat.feature.operations.resources.not_enough_text
import kg.barakat.feature.operations.resources.not_enough_title
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NotEnoughDialog(
    item: SaleItem,
    stock: Qty,
    requested: Qty,
    canRecordProduction: Boolean,
    onAction: (SaleAction) -> Unit,
) {
    val unit = saleUnitLabel(item)
    val available = "${item.toSaleUnits(stock).formatAmount()} $unit"
    Dialog(onDismissRequest = { onAction(SaleAction.DismissNotEnough) }) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
            modifier = Modifier
                .fillMaxWidth()
                .background(BarakatColors.Card, RoundedCornerShape(BarakatRadius.lg))
                .padding(Barakat.spacing.s5),
        ) {
            Text(
                text = stringResource(Res.string.not_enough_title),
                style = Barakat.type.title,
                color = BarakatColors.Ink,
            )
            Text(
                text = stringResource(
                    Res.string.not_enough_text,
                    available,
                    "${requested.formatAmount()} $unit",
                ),
                style = Barakat.type.body,
                color = BarakatColors.InkMuted,
            )
            if (canRecordProduction) {
                DialogButton(
                    text = stringResource(Res.string.not_enough_production),
                    style = BarakatButtonStyle.Primary,
                    onClick = { onAction(SaleAction.RecordProduction) },
                )
            }
            if (stock.isPositive) {
                DialogButton(
                    text = stringResource(Res.string.not_enough_sell, available),
                    style = BarakatButtonStyle.Secondary,
                    onClick = { onAction(SaleAction.SellAvailable) },
                )
            }
            DialogButton(
                text = stringResource(Res.string.cancel),
                style = BarakatButtonStyle.Ghost,
                onClick = { onAction(SaleAction.DismissNotEnough) },
            )
        }
    }
}

@Composable
private fun DialogButton(text: String, style: BarakatButtonStyle, onClick: () -> Unit) {
    BarakatButton(text = text, style = style, onClick = onClick, modifier = Modifier.fillMaxWidth())
}
