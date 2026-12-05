package kg.barakat.core.model

data class DaySummary(
    val revenue: Money,
    val costOfSales: Money,
    val writeOffLoss: Money,
    val salaries: Money,
    val otherExpenses: Money,
    val netProfit: Money,
    val salesCount: Int,
    val debtsGiven: Money,
) {
    val expenses: Money get() = writeOffLoss + salaries + otherExpenses
}
