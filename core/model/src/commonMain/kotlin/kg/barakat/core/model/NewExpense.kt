package kg.barakat.core.model

data class NewExpense(
    val title: String,
    val category: ExpenseCategory,
    val monthlyAmount: Money,
)
