package kg.barakat.feature.onboarding.expenses

import androidx.compose.runtime.Immutable
import kg.barakat.core.common.format.toMoneyOrNull
import kg.barakat.core.model.ExpenseCategory
import kg.barakat.core.model.NewExpense
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
internal data class ExpenseDraft(
    val title: String = "",
    val amount: String = "",
    val category: ExpenseCategory = ExpenseCategory.Other,
) {
    fun toNewExpense(): NewExpense? {
        val money = amount.toMoneyOrNull()?.takeIf { it.tiyin > 0 } ?: return null
        if (title.isBlank()) return null
        return NewExpense(title = title.trim(), category = category, monthlyAmount = money)
    }
}

@Immutable
internal data class ExpensesUiState(
    val saved: ImmutableList<NewExpense> = persistentListOf(),
    val draft: ExpenseDraft? = null,
    val suggestions: ImmutableList<ExpenseSuggestion> = persistentListOf(),
    val isSaving: Boolean = false,
    val hasError: Boolean = false,
)

internal sealed interface ExpensesAction {
    data class SuggestionPicked(val suggestion: ExpenseSuggestion, val title: String) :
        ExpensesAction
    data object AddOwn : ExpensesAction
    data class DraftChanged(val draft: ExpenseDraft) : ExpensesAction
    data object SaveDraft : ExpensesAction
    data object CancelDraft : ExpensesAction
    data object Continue : ExpensesAction
    data object Back : ExpensesAction
}
