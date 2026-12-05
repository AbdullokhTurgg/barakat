package kg.barakat.feature.onboarding.items

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.designsystem.BarakatTheme
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.BarakatButtonStyle
import kg.barakat.core.designsystem.component.CardList
import kg.barakat.core.designsystem.component.Chip
import kg.barakat.core.designsystem.resources.Res as DesignRes
import kg.barakat.core.designsystem.resources.ic_plus
import kg.barakat.core.model.BusinessType
import kg.barakat.core.model.ItemKind
import kg.barakat.core.ui.component.ChipFlow
import kg.barakat.core.ui.item.ItemDraft
import kg.barakat.core.ui.item.ItemDraftForm
import kg.barakat.feature.onboarding.component.OnboardingStepScaffold
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.business_save_error
import kg.barakat.feature.onboarding.resources.item_add_own
import kg.barakat.feature.onboarding.resources.items_title
import kg.barakat.feature.onboarding.resources.onboarding_next
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun ItemsRoute(viewModel: ItemsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ItemsScreen(state = state, onAction = viewModel::onAction)
}

@Composable
internal fun ItemsScreen(state: ItemsUiState, onAction: (ItemsAction) -> Unit) {
    OnboardingStepScaffold(
        step = 3,
        title = stringResource(Res.string.items_title),
        actionText = stringResource(Res.string.onboarding_next),
        actionEnabled = !state.isSaving,
        error = if (state.hasError) stringResource(Res.string.business_save_error) else null,
        onAction = { onAction(ItemsAction.Continue) },
    ) {
        if (state.saved.isNotEmpty()) {
            CardList(items = state.saved) { SavedItemRow(it) }
        }
        val draft = state.draft
        if (draft != null) {
            ItemDraftForm(
                draft = draft,
                asksSalePrice = state.asksSalePrice,
                canSave = !state.isSaving && draft.isComplete(state),
                onChange = { onAction(ItemsAction.DraftChanged(it)) },
                onSave = { onAction(ItemsAction.SaveDraft) },
                onCancel = { onAction(ItemsAction.CancelDraft) },
            )
        } else {
            SuggestionChips(state, onAction)
            BarakatButton(
                text = stringResource(Res.string.item_add_own),
                icon = vectorResource(DesignRes.drawable.ic_plus),
                style = BarakatButtonStyle.Ghost,
                onClick = { onAction(ItemsAction.AddOwn) },
            )
        }
    }
}

@Composable
private fun SuggestionChips(state: ItemsUiState, onAction: (ItemsAction) -> Unit) {
    if (state.suggestions.isEmpty()) return
    ChipFlow {
        state.suggestions.forEach { suggestion ->
            val name = stringResource(suggestion.title)
            Chip(
                text = "+ $name",
                selected = false,
                onClick = { onAction(ItemsAction.SuggestionPicked(suggestion, name)) },
            )
        }
    }
}

private fun ItemDraft.isComplete(state: ItemsUiState): Boolean =
    toNewStockItem(ItemKind.Raw, state.asksSalePrice) != null

@Preview
@Composable
private fun ItemsScreenPreview() = BarakatTheme {
    ItemsScreen(state = ItemsUiState(businessType = BusinessType.Production), onAction = {})
}
