package kg.barakat.feature.onboarding.recipe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.common.format.formatSomFraction
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kg.barakat.core.designsystem.BarakatTheme
import kg.barakat.core.designsystem.component.TextFieldCard
import kg.barakat.feature.onboarding.component.HintText
import kg.barakat.feature.onboarding.component.OnboardingStepScaffold
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.business_save_error
import kg.barakat.feature.onboarding.resources.currency_amount
import kg.barakat.feature.onboarding.resources.onboarding_skip
import kg.barakat.feature.onboarding.resources.recipe_cost
import kg.barakat.feature.onboarding.resources.service_info
import kg.barakat.core.ui.recipe.RecipeIngredients
import kg.barakat.core.ui.recipe.UnitCostCard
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
            else -> RecipeIngredientsSection(state, texts, onAction)
        }
    }
}

@Composable
private fun RecipeIngredientsSection(
    state: RecipeUiState,
    texts: RecipeTexts,
    onAction: (RecipeAction) -> Unit,
) {
    HintText(stringResource(texts.hint))
    RecipeIngredients(
        rows = state.rows,
        activeId = state.activeId,
        onActivate = { onAction(RecipeAction.Activate(it)) },
        onIncrement = { onAction(RecipeAction.Increment(it)) },
        onDecrement = { onAction(RecipeAction.Decrement(it)) },
    )
    when (state.mode) {
        RecipeMode.Product -> UnitCostCard(
            label = stringResource(Res.string.recipe_cost),
            amount = stringResource(Res.string.currency_amount, state.unitCost.formatSomFraction()),
        )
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

@Preview
@Composable
private fun RecipeScreenPreview() = BarakatTheme {
    RecipeScreen(state = RecipeUiState(name = "Хлеб", isLoading = false), onAction = {})
}
