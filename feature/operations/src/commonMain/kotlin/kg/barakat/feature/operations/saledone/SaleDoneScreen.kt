package kg.barakat.feature.operations.saledone

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.common.format.formatSigned
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.BarakatButtonStyle
import kg.barakat.core.designsystem.component.cardShadow
import kg.barakat.core.designsystem.format.qtyText
import kg.barakat.core.designsystem.resources.ic_check
import kg.barakat.core.model.SaleSummary
import kg.barakat.core.model.Money
import kg.barakat.core.navigation.OperationsRoute
import kg.barakat.feature.operations.resources.Res
import kg.barakat.feature.operations.resources.sale_done_credit
import kg.barakat.feature.operations.resources.sale_done_home
import kg.barakat.feature.operations.resources.sale_done_more
import kg.barakat.feature.operations.resources.sale_done_paid
import kg.barakat.feature.operations.resources.sale_done_stock
import kg.barakat.feature.operations.resources.sale_done_title
import kg.barakat.feature.operations.sale.moneyLabel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kg.barakat.core.designsystem.resources.Res as DesignRes

@Composable
internal fun SaleDoneRoute(
    route: OperationsRoute.SaleDone,
    viewModel: SaleDoneViewModel = koinViewModel { parametersOf(route) },
) {
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    SaleDoneScreen(
        summary = summary,
        onMoreSales = viewModel::onMoreSales,
        onHome = viewModel::onHome,
    )
}

@Composable
internal fun SaleDoneScreen(summary: SaleSummary?, onMoreSales: () -> Unit, onHome: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
        modifier = Modifier
            .fillMaxSize()
            .background(BarakatColors.Surface)
            .systemBarsPadding()
            .padding(Barakat.spacing.s4),
    ) {
        Spacer(Modifier.weight(1f))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(88.dp)
                .background(BarakatColors.Emerald100, CircleShape),
        ) {
            Icon(
                imageVector = vectorResource(DesignRes.drawable.ic_check),
                contentDescription = null,
                tint = BarakatColors.Emerald700,
                modifier = Modifier.size(44.dp),
            )
        }
        Text(
            text = stringResource(Res.string.sale_done_title),
            style = Barakat.type.title,
            color = BarakatColors.Ink,
        )
        summary?.let { SaleDetails(it) }
        Spacer(Modifier.weight(1f))
        BarakatButton(
            text = stringResource(Res.string.sale_done_more),
            onClick = onMoreSales,
            modifier = Modifier.fillMaxWidth(),
        )
        BarakatButton(
            text = stringResource(Res.string.sale_done_home),
            style = BarakatButtonStyle.Ghost,
            onClick = onHome,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun SaleDetails(summary: SaleSummary) {
    Text(
        text = "${summary.itemName} ${qtyText(summary.qty, summary.baseUnit)} · " +
            moneyLabel(summary.total),
        style = Barakat.type.body,
        color = BarakatColors.InkMuted,
        textAlign = TextAlign.Center,
    )
    val shape = RoundedCornerShape(BarakatRadius.md)
    Column(
        verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s2),
        modifier = Modifier
            .fillMaxWidth()
            .cardShadow(shape)
            .background(BarakatColors.Card, shape)
            .padding(Barakat.spacing.s4),
    ) {
        if (summary.paid > Money.Zero) {
            Text(
                text = stringResource(Res.string.sale_done_paid) + " " +
                    summary.paid.formatSigned(),
                style = Barakat.type.body,
                color = BarakatColors.Emerald500,
            )
        }
        if (summary.debt > Money.Zero) {
            Text(
                text = stringResource(Res.string.sale_done_credit, summary.clientName.orEmpty()) +
                    " " + moneyLabel(summary.debt),
                style = Barakat.type.body,
                color = BarakatColors.Gold900,
            )
        }
        Text(
            text = stringResource(
                Res.string.sale_done_stock,
                qtyText(summary.stockBefore, summary.baseUnit),
                qtyText(summary.stockAfter, summary.baseUnit),
            ),
            style = Barakat.type.body,
            color = BarakatColors.Ink,
        )
    }
}
