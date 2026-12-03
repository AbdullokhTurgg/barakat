package kg.barakat.feature.onboarding.recipe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.common.format.formatSomFraction
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kg.barakat.core.designsystem.BarakatTheme
import kg.barakat.core.designsystem.component.CardList
import kg.barakat.core.designsystem.component.TextFieldCard
import kg.barakat.core.designsystem.component.cardShadow
import kg.barakat.core.model.Money
import kg.barakat.feature.onboarding.component.HintText
import kg.barakat.feature.onboarding.component.OnboardingStepScaffold
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.business_save_error
import kg.barakat.feature.onboarding.resources.currency_amount
import kg.barakat.feature.onboarding.resources.onboarding_skip
import kg.barakat.feature.onboarding.resources.recipe_cost
import kg.barakat.feature.onboarding.resources.recipe_empty
import kg.barakat.feature.onboarding.resources.recipe_hint
import kg.barakat.feature.onboarding.resources.recipe_product_name
import kg.barakat.feature.onboarding.resources.recipe_product_placeholder
import kg.barakat.feature.onboarding.resources.recipe_retail_price
import kg.barakat.feature.onboarding.resources.recipe_save
import kg.barakat.feature.onboarding.resources.recipe_title
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun RecipeRoute(viewModel: RecipeViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    RecipeScreen(state = state, onAction = viewModel::onAction)
}

@Composable
internal fun RecipeScreen(state: RecipeUiState, onAction: (RecipeAction) -> Unit) {
    OnboardingStepScaffold(
        step = 4,
        subtitle = state.name.trim().ifEmpty { null },
        title = stringResource(Res.string.recipe_title),
        actionText = stringResource(Res.string.recipe_save),
        actionEnabled = state.canSave,
        error = if (state.hasError) stringResource(Res.string.business_save_error) else null,
        onAction = { onAction(RecipeAction.Save) },
        skipText = stringResource(Res.string.onboarding_skip),
        onSkip = { onAction(RecipeAction.Skip) },
        onBack = { onAction(RecipeAction.Back) },
    ) {
        TextFieldCard(
            label = stringResource(Res.string.recipe_product_name),
            value = state.name,
            placeholder = stringResource(Res.string.recipe_product_placeholder),
            onValueChange = { onAction(RecipeAction.NameChanged(it)) },
        )
        TextFieldCard(
            label = stringResource(Res.string.recipe_retail_price),
            value = state.retailPrice,
            keyboardType = KeyboardType.Decimal,
            onValueChange = { onAction(RecipeAction.RetailPriceChanged(it)) },
        )
        when {
            state.isLoading -> Unit
            state.rows.isEmpty() -> HintText(stringResource(Res.string.recipe_empty))
            else -> RecipeIngredients(state, onAction)
        }
    }
}

@Composable
private fun RecipeIngredients(state: RecipeUiState, onAction: (RecipeAction) -> Unit) {
    HintText(stringResource(Res.string.recipe_hint))
    state.rows.firstOrNull { it.component.id == state.activeId }?.let { active ->
        ActiveRecipeRow(
            row = active,
            onIncrement = { onAction(RecipeAction.Increment(active.component.id)) },
            onDecrement = { onAction(RecipeAction.Decrement(active.component.id)) },
        )
    }
    val others = state.rows.filter { it.component.id != state.activeId }.toImmutableList()
    if (others.isNotEmpty()) {
        CardList(items = others) { row ->
            RecipeRowItem(
                row = row,
                onClick = { onAction(RecipeAction.Activate(row.component.id)) },
            )
        }
    }
    UnitCostCard(state.unitCost)
}

@Composable
private fun UnitCostCard(cost: Money) {
    val shape = RoundedCornerShape(BarakatRadius.md)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .cardShadow(shape)
            .background(BarakatColors.Card, shape)
            .padding(Barakat.spacing.s4),
    ) {
        Text(
            text = stringResource(Res.string.recipe_cost),
            style = Barakat.type.label,
            color = BarakatColors.InkMuted,
        )
        Text(
            text = stringResource(Res.string.currency_amount, cost.formatSomFraction()),
            style = Barakat.type.amount,
            color = BarakatColors.Ink,
        )
    }
}

@Preview
@Composable
private fun RecipeScreenPreview() = BarakatTheme {
    RecipeScreen(state = RecipeUiState(name = "Хлеб", isLoading = false), onAction = {})
}
