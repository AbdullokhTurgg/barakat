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
import kg.barakat.feature.onboarding.resources.service_info
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun RecipeRoute(
    mode: RecipeMode,
    viewModel: RecipeViewModel = koinViewModel(key = mode.name) { parametersOf(mode) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    RecipeScreen(state = state, onAction = viewModel::onAction)
}

@Composable
internal fun RecipeScreen(state: RecipeUiState, onAction: (RecipeAction) -> Unit) {
    val texts = state.mode.texts
    OnboardingStepScaffold(
        step = 4,
        subtitle = state.name.trim().ifEmpty { null },
        title = stringResource(texts.title),
        actionText = stringResource(texts.save),
        actionEnabled = state.canSave,
        error = if (state.hasError) stringResource(Res.string.business_save_error) else null,
        onAction = { onAction(RecipeAction.Save) },
        skipText = stringResource(Res.string.onboarding_skip),
        onSkip = { onAction(RecipeAction.Skip) },
        onBack = { onAction(RecipeAction.Back) },
    ) {
        TextFieldCard(
            label = stringResource(texts.name),
            value = state.name,
            placeholder = stringResource(texts.namePlaceholder),
            onValueChange = { onAction(RecipeAction.NameChanged(it)) },
        )
        TextFieldCard(
            label = stringResource(texts.price),
            value = state.retailPrice,
            keyboardType = KeyboardType.Decimal,
            onValueChange = { onAction(RecipeAction.RetailPriceChanged(it)) },
        )
        when {
            state.isLoading -> Unit
            state.rows.isEmpty() -> HintText(stringResource(texts.empty))
            else -> RecipeIngredients(state, texts, onAction)
        }
    }
}

@Composable
private fun RecipeIngredients(
    state: RecipeUiState,
    texts: RecipeTexts,
    onAction: (RecipeAction) -> Unit,
) {
    HintText(stringResource(texts.hint))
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
    when (state.mode) {
        RecipeMode.Product -> UnitCostCard(state.unitCost)
        RecipeMode.Service -> InfoCard(stringResource(Res.string.service_info))
    }
}

@Composable
private fun InfoCard(text: String) {
    Text(
        text = text,
        style = Barakat.type.body,
        color = BarakatColors.Emerald900,
        modifier = Modifier
            .fillMaxWidth()
            .background(BarakatColors.Emerald100, RoundedCornerShape(BarakatRadius.md))
            .padding(Barakat.spacing.s4),
    )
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
