package kg.barakat.core.data.expense

import kg.barakat.core.model.NewExpense

interface ExpenseRepository {
    suspend fun createMonthly(expense: NewExpense): Result<Unit>
}
