package kg.barakat.core.model

import kotlinx.datetime.LocalDate

sealed interface SalePayment {
    data object Paid : SalePayment

    data class Credit(
        val clientId: String,
        val dueDate: LocalDate?,
        val paidNow: Money = Money.Zero,
    ) : SalePayment
}
