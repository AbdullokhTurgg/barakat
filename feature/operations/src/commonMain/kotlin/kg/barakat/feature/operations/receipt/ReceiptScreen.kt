package kg.barakat.feature.operations.receipt

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.common.format.formatSigned
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.CardList
import kg.barakat.core.designsystem.component.ChevronRight
import kg.barakat.core.designsystem.component.FieldCard
import kg.barakat.core.designsystem.component.OperationRow
import kg.barakat.core.designsystem.component.QuantityInput
import kg.barakat.core.designsystem.component.RowTone
import kg.barakat.core.designsystem.component.SegmentedControl
import kg.barakat.core.designsystem.component.StockAlert
import kg.barakat.core.designsystem.component.TextFieldCard
import kg.barakat.core.designsystem.component.TopBar
import kg.barakat.core.designsystem.component.cardShadow
import kg.barakat.core.designsystem.format.qtyText
import kg.barakat.core.designsystem.resources.ic_package
import kg.barakat.core.navigation.OperationsRoute
import kg.barakat.core.ui.item.purchaseUnitName
import kg.barakat.feature.operations.resources.Res
import kg.barakat.feature.operations.resources.operation_error
import kg.barakat.feature.operations.resources.receipt_choose
import kg.barakat.feature.operations.resources.receipt_debt
import kg.barakat.feature.operations.resources.receipt_empty
import kg.barakat.feature.operations.resources.receipt_now
import kg.barakat.feature.operations.resources.receipt_paid
import kg.barakat.feature.operations.resources.receipt_price
import kg.barakat.feature.operations.resources.receipt_price_diff
import kg.barakat.feature.operations.resources.receipt_quantity
import kg.barakat.feature.operations.resources.receipt_save
import kg.barakat.feature.operations.resources.receipt_subtitle
import kg.barakat.feature.operations.resources.receipt_title
import kg.barakat.feature.operations.resources.receipt_total
import kg.barakat.feature.operations.resources.receipt_will_be
import kg.barakat.feature.operations.sale.moneyLabel
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kg.barakat.core.designsystem.resources.Res as DesignRes

@Composable
internal fun ReceiptRoute(
    route: OperationsRoute.Receipt,
    viewModel: ReceiptViewModel = koinViewModel { parametersOf(route) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ReceiptScreen(state = state, onAction = viewModel::onAction)
}

@Composable
internal fun ReceiptScreen(state: ReceiptUiState, onAction: (ReceiptAction) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(BarakatColors.Surface)
            .imePadding(),
    ) {
        TopBar(
            title = stringResource(Res.string.receipt_title),
            subtitle = stringResource(Res.string.receipt_subtitle),
            onBack = { onAction(ReceiptAction.Back) },
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Barakat.spacing.s4, vertical = Barakat.spacing.s2),
        ) {
            val selected = state.selected
            when {
                state.isLoading -> Unit
                state.items.isEmpty() -> Hint(stringResource(Res.string.receipt_empty))
                selected == null -> ItemPicker(state, onAction)
                else -> ReceiptForm(state, selected, onAction)
            }
        }
        if (state.selected != null) ReceiptFooter(state, onAction)
    }
}

@Composable
private fun ItemPicker(state: ReceiptUiState, onAction: (ReceiptAction) -> Unit) {
    Hint(stringResource(Res.string.receipt_choose))
    val icon = vectorResource(DesignRes.drawable.ic_package)
    CardList(items = state.items) { item ->
        OperationRow(
            icon = icon,
            tone = RowTone.In,
            title = item.component.name,
            subtitle = stringResource(Res.string.receipt_now, stockText(item)),
            onClick = { onAction(ReceiptAction.Select(item)) },
        )
    }
}

@Composable
private fun ReceiptForm(
    state: ReceiptUiState,
    item: ReceiptItem,
    onAction: (ReceiptAction) -> Unit,
) {
    val unitName = item.component.purchaseUnit?.let { purchaseUnitName(it) }.orEmpty()
    FieldCard(
        label = stringResource(Res.string.receipt_now, stockText(item)),
        value = item.component.name,
        trailing = { ChevronRight() },
        onClick = { onAction(ReceiptAction.ChangeItem) },
    )
    QuantityCard(
        title = stringResource(
            Res.string.receipt_quantity,
            unitName,
            qtyText(item.unitSize, item.component.baseUnit),
        ),
        state = state,
        unitName = unitName,
        onAction = onAction,
    )
    TextFieldCard(
        label = stringResource(Res.string.receipt_price, unitName),
        value = state.price,
        keyboardType = KeyboardType.Decimal,
        onValueChange = { onAction(ReceiptAction.PriceChanged(it)) },
    )
    state.priceChange?.let {
        Hint(stringResource(Res.string.receipt_price_diff, it.formatSigned()))
    }
    SegmentedControl(
        options = persistentListOf(
            stringResource(Res.string.receipt_paid),
            stringResource(Res.string.receipt_debt),
        ),
        selectedIndex = if (state.supplierPaid) 0 else 1,
        onSelect = { onAction(ReceiptAction.PaidChanged(it == 0)) },
    )
    state.stockAfter?.let {
        StockAlert(
            text = stringResource(Res.string.receipt_will_be, qtyText(it, item.component.baseUnit)),
        )
    }
}

@Composable
private fun QuantityCard(
    title: String,
    state: ReceiptUiState,
    unitName: String,
    onAction: (ReceiptAction) -> Unit,
) {
    val shape = RoundedCornerShape(BarakatRadius.md)
    Column(
        verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s2),
        modifier = Modifier
            .fillMaxWidth()
            .cardShadow(shape)
            .background(BarakatColors.Card, shape)
            .padding(Barakat.spacing.s4),
    ) {
        Hint(title)
        QuantityInput(
            value = state.quantity,
            unit = unitName,
            onValueChange = { onAction(ReceiptAction.QuantityChanged(it)) },
            onDecrement = { onAction(ReceiptAction.Decrement) },
            onIncrement = { onAction(ReceiptAction.Increment) },
        )
    }
}

@Composable
private fun ReceiptFooter(state: ReceiptUiState, onAction: (ReceiptAction) -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
        modifier = Modifier
            .navigationBarsPadding()
            .padding(Barakat.spacing.s4),
    ) {
        state.total?.let { total ->
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Hint(stringResource(Res.string.receipt_total))
                Text(
                    text = moneyLabel(-total),
                    style = Barakat.type.amount,
                    color = BarakatColors.Danger500,
                )
            }
        }
        if (state.hasError) {
            Text(
                text = stringResource(Res.string.operation_error),
                style = Barakat.type.label,
                color = BarakatColors.Danger500,
            )
        }
        BarakatButton(
            text = stringResource(Res.string.receipt_save),
            enabled = state.canSave,
            onClick = { onAction(ReceiptAction.Save) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun stockText(item: ReceiptItem): String = qtyText(item.stock, item.component.baseUnit)

@Composable
private fun Hint(text: String) {
    Text(text = text, style = Barakat.type.label, color = BarakatColors.InkMuted)
}
