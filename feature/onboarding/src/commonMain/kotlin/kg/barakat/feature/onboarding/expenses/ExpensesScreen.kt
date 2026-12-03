package kg.barakat.feature.onboarding.expenses

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.common.format.formatSom
import kg.barakat.core.designsystem.BarakatTheme
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.BarakatButtonStyle
import kg.barakat.core.designsystem.component.CardList
import kg.barakat.core.designsystem.component.Chip
import kg.barakat.core.designsystem.component.OperationRow
import kg.barakat.core.designsystem.component.RowTone
import kg.barakat.core.designsystem.resources.ic_clock
import kg.barakat.core.designsystem.resources.ic_plus
import kg.barakat.feature.onboarding.component.ChipFlow
import kg.barakat.feature.onboarding.component.HintText
import kg.barakat.feature.onboarding.component.OnboardingStepScaffold
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.business_save_error
import kg.barakat.feature.onboarding.resources.expense_add
import kg.barakat.feature.onboarding.resources.expense_monthly
import kg.barakat.feature.onboarding.resources.expenses_hint
import kg.barakat.feature.onboarding.resources.expenses_title
import kg.barakat.feature.onboarding.resources.onboarding_next
import kg.barakat.feature.onboarding.resources.onboarding_skip
import kg.barakat.feature.onboarding.resources.step_optional
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel
import kg.barakat.core.designsystem.resources.Res as DesignRes

@Composable
internal fun ExpensesRoute(viewModel: ExpensesViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ExpensesScreen(state = state, onAction = viewModel::onAction)
}

@Composable
internal fun ExpensesScreen(state: ExpensesUiState, onAction: (ExpensesAction) -> Unit) {
    OnboardingStepScaffold(
        step = 5,
        subtitle = stringResource(Res.string.step_optional),
        title = stringResource(Res.string.expenses_title),
        actionText = stringResource(Res.string.onboarding_next),
        actionEnabled = !state.isSaving,
        error = if (state.hasError) stringResource(Res.string.business_save_error) else null,
        onAction = { onAction(ExpensesAction.Continue) },
        skipText = stringResource(Res.string.onboarding_skip).takeIf { state.saved.isEmpty() },
        onSkip = { onAction(ExpensesAction.Continue) },
        onBack = { onAction(ExpensesAction.Back) },
    ) {
        HintText(stringResource(Res.string.expenses_hint))
        if (state.saved.isNotEmpty()) {
            val monthly = stringResource(Res.string.expense_monthly)
            val icon = vectorResource(DesignRes.drawable.ic_clock)
            CardList(items = state.saved) { expense ->
                OperationRow(
                    icon = icon,
                    tone = RowTone.Out,
                    title = expense.title,
                    subtitle = monthly,
                    amount = expense.monthlyAmount.formatSom(),
                )
            }
        }
        val draft = state.draft
        if (draft != null) {
            ExpenseDraftForm(
                draft = draft,
                canSave = !state.isSaving && draft.toNewExpense() != null,
                onChange = { onAction(ExpensesAction.DraftChanged(it)) },
                onSave = { onAction(ExpensesAction.SaveDraft) },
                onCancel = { onAction(ExpensesAction.CancelDraft) },
            )
        } else {
            SuggestionChips(state, onAction)
            BarakatButton(
                text = stringResource(Res.string.expense_add),
                icon = vectorResource(DesignRes.drawable.ic_plus),
                style = BarakatButtonStyle.Ghost,
                onClick = { onAction(ExpensesAction.AddOwn) },
            )
        }
    }
}

@Composable
private fun SuggestionChips(state: ExpensesUiState, onAction: (ExpensesAction) -> Unit) {
    if (state.suggestions.isEmpty()) return
    ChipFlow {
        state.suggestions.forEach { suggestion ->
            val title = stringResource(suggestion.title)
            Chip(
                text = "+ $title",
                selected = false,
                onClick = { onAction(ExpensesAction.SuggestionPicked(suggestion, title)) },
            )
        }
    }
}

@Preview
@Composable
private fun ExpensesScreenPreview() = BarakatTheme {
    ExpensesScreen(state = ExpensesUiState(), onAction = {})
}
