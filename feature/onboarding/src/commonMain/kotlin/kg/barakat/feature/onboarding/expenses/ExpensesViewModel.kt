package kg.barakat.feature.onboarding.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kg.barakat.core.data.expense.ExpenseRepository
import kg.barakat.core.navigation.Navigator
import kg.barakat.core.navigation.OnboardingRoute
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
internal class ExpensesViewModel(
    private val expenses: ExpenseRepository,
    private val navigator: Navigator,
) : ViewModel() {

    private val usedSuggestions = mutableSetOf<ExpenseSuggestion>()

    private val mutableState = MutableStateFlow(ExpensesUiState(suggestions = suggestions()))
    val state: StateFlow<ExpensesUiState> = mutableState.asStateFlow()

    fun onAction(action: ExpensesAction) {
        when (action) {
            is ExpensesAction.SuggestionPicked -> pick(action.suggestion, action.title)
            ExpensesAction.AddOwn -> mutableState.update { it.copy(draft = ExpenseDraft()) }
            is ExpensesAction.DraftChanged -> mutableState.update { it.copy(draft = action.draft) }
            ExpensesAction.SaveDraft -> save()
            ExpensesAction.CancelDraft -> mutableState.update { it.copy(draft = null) }
            ExpensesAction.Continue -> navigator.navigate(OnboardingRoute.Invite)
            ExpensesAction.Back -> navigator.back()
        }
    }

    private fun pick(suggestion: ExpenseSuggestion, title: String) {
        usedSuggestions += suggestion
        mutableState.update {
            it.copy(
                draft = ExpenseDraft(title = title, category = suggestion.category),
                suggestions = suggestions(),
            )
        }
    }

    private fun save() {
        val expense = state.value.draft?.toNewExpense() ?: return
        if (state.value.isSaving) return
        mutableState.update { it.copy(isSaving = true, hasError = false) }
        viewModelScope.launch {
            expenses.createMonthly(expense)
                .onSuccess {
                    mutableState.update {
                        it.copy(
                            saved = (it.saved + expense).toPersistentList(),
                            draft = null,
                            isSaving = false,
                        )
                    }
                }
                .onFailure { mutableState.update { it.copy(isSaving = false, hasError = true) } }
        }
    }

    private fun suggestions() = ExpenseSuggestion.entries
        .filterNot { it in usedSuggestions }
        .toImmutableList()
}
