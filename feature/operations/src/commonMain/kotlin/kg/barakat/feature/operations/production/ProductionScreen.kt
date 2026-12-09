package kg.barakat.feature.operations.production

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.CardList
import kg.barakat.core.designsystem.component.ChevronRight
import kg.barakat.core.designsystem.component.FieldCard
import kg.barakat.core.designsystem.component.IconBadge
import kg.barakat.core.designsystem.component.OperationRow
import kg.barakat.core.designsystem.component.QuantityInput
import kg.barakat.core.designsystem.component.RowTone
import kg.barakat.core.designsystem.component.StockAlert
import kg.barakat.core.designsystem.component.TopBar
import kg.barakat.core.designsystem.component.cardShadow
import kg.barakat.core.designsystem.format.qtyText
import kg.barakat.core.designsystem.resources.ic_flame
import kg.barakat.core.designsystem.resources.ic_package
import kg.barakat.core.model.BaseUnit
import kg.barakat.core.model.ProductionItem
import kg.barakat.core.model.Qty
import kg.barakat.core.navigation.OperationsRoute
import kg.barakat.feature.operations.resources.Res
import kg.barakat.feature.operations.resources.operation_error
import kg.barakat.feature.operations.resources.production_choose
import kg.barakat.feature.operations.resources.production_empty
import kg.barakat.feature.operations.resources.production_left
import kg.barakat.feature.operations.resources.production_left_days
import kg.barakat.feature.operations.resources.production_low
import kg.barakat.feature.operations.resources.production_now
import kg.barakat.feature.operations.resources.production_quantity
import kg.barakat.feature.operations.resources.production_quantity_pcs
import kg.barakat.feature.operations.resources.production_recipe
import kg.barakat.feature.operations.resources.production_save
import kg.barakat.feature.operations.resources.production_short
import kg.barakat.feature.operations.resources.production_subtitle
import kg.barakat.feature.operations.resources.production_title
import kg.barakat.feature.operations.resources.production_what
import kg.barakat.feature.operations.sale.unitLabel
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kg.barakat.core.designsystem.resources.Res as DesignRes

@Composable
internal fun ProductionRoute(
    route: OperationsRoute.Production,
    viewModel: ProductionViewModel = koinViewModel { parametersOf(route) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ProductionScreen(state = state, onAction = viewModel::onAction)
}

@Composable
internal fun ProductionScreen(state: ProductionUiState, onAction: (ProductionAction) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(BarakatColors.Surface)
            .imePadding(),
    ) {
        TopBar(
            title = stringResource(Res.string.production_title),
            subtitle = stringResource(Res.string.production_subtitle, state.authorName),
            onBack = { onAction(ProductionAction.Back) },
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
                state.items.isEmpty() -> Hint(stringResource(Res.string.production_empty))
                selected == null -> ItemPicker(state, onAction)
                else -> ProductionForm(state, selected, onAction)
            }
        }
        if (state.selected != null) ProductionFooter(state, onAction)
    }
}

@Composable
private fun ItemPicker(state: ProductionUiState, onAction: (ProductionAction) -> Unit) {
    Hint(stringResource(Res.string.production_choose))
    val icon = vectorResource(DesignRes.drawable.ic_flame)
    CardList(items = state.items) { item ->
        OperationRow(
            icon = icon,
            tone = RowTone.In,
            title = item.name,
            subtitle = stringResource(Res.string.production_now, stockText(state, item)),
            onClick = { onAction(ProductionAction.Select(item)) },
        )
    }
}

@Composable
private fun ProductionForm(
    state: ProductionUiState,
    item: ProductionItem,
    onAction: (ProductionAction) -> Unit,
) {
    FieldCard(
        label = stringResource(Res.string.production_what),
        value = item.name,
        leading = {
            IconBadge(
                icon = vectorResource(DesignRes.drawable.ic_flame),
                container = BarakatColors.Surface,
                content = BarakatColors.InkMuted,
            )
        },
        trailing = { ChevronRight() },
        onClick = { onAction(ProductionAction.ChangeItem) },
    )
    QuantityCard(state = state, item = item, onAction = onAction)
    if (state.consumption.isNotEmpty()) {
        Hint(stringResource(Res.string.production_recipe))
        ConsumptionList(state.consumption)
    }
    val shortage = state.shortage
    val runningLow = state.runningLow
    when {
        shortage != null -> StockAlert(
            text = stringResource(
                Res.string.production_short,
                shortage.component.name,
                qtyText(shortage.component.qty, shortage.component.baseUnit),
                qtyText(shortage.amount, shortage.component.baseUnit),
            ),
        )
        runningLow != null -> {
            val days = runningLow.daysLeft ?: 0
            StockAlert(
                text = pluralStringResource(
                    Res.plurals.production_low,
                    days,
                    runningLow.component.name,
                    days,
                ),
            )
        }
    }
}

@Composable
private fun QuantityCard(
    state: ProductionUiState,
    item: ProductionItem,
    onAction: (ProductionAction) -> Unit,
) {
    val unit = unitLabel(item.baseUnit)
    val title = if (item.baseUnit == BaseUnit.Piece) {
        stringResource(Res.string.production_quantity_pcs)
    } else {
        stringResource(Res.string.production_quantity, unit)
    }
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
            unit = unit,
            onValueChange = { onAction(ProductionAction.QuantityChanged(it)) },
            onDecrement = { onAction(ProductionAction.Decrement) },
            onIncrement = { onAction(ProductionAction.Increment) },
        )
    }
}

@Composable
private fun ConsumptionList(consumption: ImmutableList<Consumption>) {
    val icon = vectorResource(DesignRes.drawable.ic_package)
    CardList(items = consumption) { line ->
        val unit = line.component.baseUnit
        val after = qtyText(line.stockAfter, unit)
        val days = line.daysLeft
        OperationRow(
            icon = icon,
            tone = RowTone.Out,
            title = line.component.name,
            subtitle = if (days != null) {
                pluralStringResource(Res.plurals.production_left_days, days, after, days)
            } else {
                stringResource(Res.string.production_left, after)
            },
            amount = "$MINUS${qtyText(line.amount, unit)}",
        )
    }
}

@Composable
private fun ProductionFooter(state: ProductionUiState, onAction: (ProductionAction) -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
        modifier = Modifier
            .navigationBarsPadding()
            .padding(Barakat.spacing.s4),
    ) {
        if (state.hasError) {
            Text(
                text = stringResource(Res.string.operation_error),
                style = Barakat.type.label,
                color = BarakatColors.Danger500,
            )
        }
        BarakatButton(
            text = stringResource(Res.string.production_save),
            enabled = state.canSave,
            onClick = { onAction(ProductionAction.Save) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun stockText(state: ProductionUiState, item: ProductionItem): String =
    qtyText(state.stock[item.id]?.qty ?: Qty.Zero, item.baseUnit)

@Composable
private fun Hint(text: String) {
    Text(text = text, style = Barakat.type.label, color = BarakatColors.InkMuted)
}

private const val MINUS = '−'
