package kg.barakat.feature.onboarding.expenses

import kg.barakat.core.model.ExpenseCategory
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.suggest_rent
import kg.barakat.feature.onboarding.resources.suggest_transport
import kg.barakat.feature.onboarding.resources.suggest_utilities
import org.jetbrains.compose.resources.StringResource

internal enum class ExpenseSuggestion(val category: ExpenseCategory, val title: StringResource) {
    Rent(ExpenseCategory.Rent, Res.string.suggest_rent),
    Utilities(ExpenseCategory.Utilities, Res.string.suggest_utilities),
    Transport(ExpenseCategory.Transport, Res.string.suggest_transport),
}
