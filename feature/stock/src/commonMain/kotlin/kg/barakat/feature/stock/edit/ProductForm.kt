package kg.barakat.feature.stock.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import kg.barakat.core.common.format.formatSomFraction
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.BarakatButtonStyle
import kg.barakat.core.designsystem.component.TextFieldCard
import kg.barakat.core.ui.recipe.RecipeIngredients
import kg.barakat.core.ui.recipe.UnitCostCard
import kg.barakat.feature.stock.resources.Res
import kg.barakat.feature.stock.resources.product_cancel
import kg.barakat.feature.stock.resources.product_cost
import kg.barakat.feature.stock.resources.product_cost_value
import kg.barakat.feature.stock.resources.product_empty
import kg.barakat.feature.stock.resources.product_hint
import kg.barakat.feature.stock.resources.product_name
import kg.barakat.feature.stock.resources.product_placeholder
import kg.barakat.feature.stock.resources.product_price
import kg.barakat.feature.stock.resources.product_save
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ProductForm(state: ItemEditUiState, onAction: (ItemEditAction) -> Unit) {
    val draft = state.draft
    TextFieldCard(
        label = stringResource(Res.string.product_name),
        value = draft.name,
        placeholder = stringResource(Res.string.product_placeholder),
        onValueChange = { onAction(ItemEditAction.DraftChanged(draft.copy(name = it))) },
    )
    TextFieldCard(
        label = stringResource(Res.string.product_price),
        value = draft.salePrice,
        keyboardType = KeyboardType.Decimal,
        onValueChange = { onAction(ItemEditAction.DraftChanged(draft.copy(salePrice = it))) },
    )
    if (state.recipe.isEmpty()) {
        Hint(stringResource(Res.string.product_empty))
    } else {
        Hint(stringResource(Res.string.product_hint))
        RecipeIngredients(
            rows = state.recipe,
            activeId = state.activeId,
            onActivate = { onAction(ItemEditAction.ActivateComponent(it)) },
            onIncrement = { onAction(ItemEditAction.IncrementComponent(it)) },
            onDecrement = { onAction(ItemEditAction.DecrementComponent(it)) },
        )
        val cost = state.unitCost.formatSomFraction()
        UnitCostCard(
            label = stringResource(Res.string.product_cost),
            amount = stringResource(Res.string.product_cost_value, cost),
        )
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
        modifier = Modifier.fillMaxWidth(),
    ) {
        BarakatButton(
            text = stringResource(Res.string.product_cancel),
            style = BarakatButtonStyle.Ghost,
            onClick = { onAction(ItemEditAction.Back) },
            modifier = Modifier.weight(1f),
        )
        BarakatButton(
            text = stringResource(Res.string.product_save),
            style = BarakatButtonStyle.Secondary,
            enabled = state.canSave,
            onClick = { onAction(ItemEditAction.Save) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun Hint(text: String) {
    Text(text = text, style = Barakat.type.label, color = BarakatColors.InkMuted)
}
