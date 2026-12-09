package kg.barakat.feature.operations.sale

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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.ChevronRight
import kg.barakat.core.designsystem.component.FieldCard
import kg.barakat.core.designsystem.component.Pill
import kg.barakat.core.designsystem.component.PillTone
import kg.barakat.core.designsystem.component.QuantityInput
import kg.barakat.core.designsystem.component.SegmentedControl
import kg.barakat.core.designsystem.component.TopBar
import kg.barakat.core.designsystem.component.cardShadow
import kg.barakat.core.model.PriceType
import kg.barakat.core.model.SaleItem
import kg.barakat.core.navigation.OperationsRoute
import kg.barakat.feature.operations.resources.Res
import kg.barakat.feature.operations.resources.operation_error
import kg.barakat.feature.operations.resources.sale_choose
import kg.barakat.feature.operations.resources.sale_debt_pill
import kg.barakat.feature.operations.resources.sale_empty
import kg.barakat.feature.operations.resources.sale_in_stock
import kg.barakat.feature.operations.resources.sale_item
import kg.barakat.feature.operations.resources.sale_no_price
import kg.barakat.feature.operations.resources.sale_quantity
import kg.barakat.feature.operations.resources.sale_retail
import kg.barakat.feature.operations.resources.sale_save
import kg.barakat.feature.operations.resources.sale_title
import kg.barakat.feature.operations.resources.sale_total
import kg.barakat.feature.operations.resources.sale_total_debt
import kg.barakat.feature.operations.resources.sale_wholesale
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private val PriceTypes = listOf(PriceType.Retail, PriceType.Wholesale)

@Composable
internal fun SaleRoute(
    route: OperationsRoute.Sale,
    viewModel: SaleViewModel = koinViewModel { parametersOf(route) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SaleScreen(state = state, onAction = viewModel::onAction)
}

@Composable
internal fun SaleScreen(state: SaleUiState, onAction: (SaleAction) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(BarakatColors.Surface)
            .imePadding(),
    ) {
        TopBar(
            title = stringResource(Res.string.sale_title),
            onBack = { onAction(SaleAction.Back) },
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
                state.items.isEmpty() -> Hint(stringResource(Res.string.sale_empty))
                selected == null -> {
                    Hint(stringResource(Res.string.sale_choose))
                    SaleItemPicker(state.items) { onAction(SaleAction.Select(it)) }
                }
                else -> SaleForm(state, selected, onAction)
            }
        }
        if (state.selected != null) SaleFooter(state, onAction)
    }
    if (state.isClientSheetOpen) ClientSheet(state, onAction)
    val item = state.selected
    val stock = state.notEnoughStock
    if (item != null && stock != null) {
        NotEnoughDialog(
            item = item,
            stock = stock,
            requested = state.saleUnits,
            canRecordProduction = state.canRecordProduction,
            onAction = onAction,
        )
    }
}

@Composable
private fun SaleForm(state: SaleUiState, item: SaleItem, onAction: (SaleAction) -> Unit) {
    FieldCard(
        label = stringResource(Res.string.sale_item),
        value = item.name,
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Hint(stringResource(Res.string.sale_in_stock, stockLabel(item)))
                ChevronRight()
            }
        },
        onClick = { onAction(SaleAction.ChangeItem) },
    )
    val wholesale = item.wholesalePrice
    val retail = item.retailPrice
    when {
        retail == null -> Hint(stringResource(Res.string.sale_no_price))
        wholesale != null -> SegmentedControl(
            options = persistentListOf(
                stringResource(Res.string.sale_retail, moneyLabel(retail)),
                stringResource(Res.string.sale_wholesale, moneyLabel(wholesale)),
            ),
            selectedIndex = PriceTypes.indexOf(state.priceType),
            onSelect = { onAction(SaleAction.PriceTypeChanged(PriceTypes[it])) },
        )
    }
    QuantityCard(state, item, onAction)
    PaymentSection(state, onAction)
}

@Composable
private fun QuantityCard(state: SaleUiState, item: SaleItem, onAction: (SaleAction) -> Unit) {
    val shape = RoundedCornerShape(BarakatRadius.md)
    Column(
        verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s2),
        modifier = Modifier
            .fillMaxWidth()
            .cardShadow(shape)
            .background(BarakatColors.Card, shape)
            .padding(Barakat.spacing.s4),
    ) {
        Hint(stringResource(Res.string.sale_quantity))
        QuantityInput(
            value = state.quantity,
            unit = saleUnitLabel(item),
            onValueChange = { onAction(SaleAction.QuantityChanged(it)) },
            onDecrement = { onAction(SaleAction.Decrement) },
            onIncrement = { onAction(SaleAction.Increment) },
        )
    }
}

@Composable
private fun SaleFooter(state: SaleUiState, onAction: (SaleAction) -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
        modifier = Modifier
            .navigationBarsPadding()
            .padding(Barakat.spacing.s4),
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                Hint(
                    stringResource(
                        if (state.isCredit) Res.string.sale_total_debt else Res.string.sale_total,
                    ),
                )
                Text(
                    text = moneyLabel(if (state.isCredit) state.debt else state.total),
                    style = Barakat.type.amount,
                    color = BarakatColors.Ink,
                )
            }
            if (state.isCredit) {
                Pill(text = stringResource(Res.string.sale_debt_pill), tone = PillTone.Gold)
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
            text = stringResource(Res.string.sale_save),
            enabled = state.canSave,
            onClick = { onAction(SaleAction.Save) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun Hint(text: String) {
    Text(text = text, style = Barakat.type.label, color = BarakatColors.InkMuted)
}
