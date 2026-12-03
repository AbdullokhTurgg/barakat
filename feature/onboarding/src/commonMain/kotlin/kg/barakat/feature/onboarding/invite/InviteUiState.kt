package kg.barakat.feature.onboarding.invite

import androidx.compose.runtime.Immutable
import kg.barakat.core.common.format.toMoneyOrNull
import kg.barakat.core.model.NewWorker
import kg.barakat.core.model.PayPeriod
import kg.barakat.core.model.WorkerInvite

@Immutable
internal data class InviteUiState(
    val name: String = "",
    val jobTitle: String = "",
    val period: PayPeriod? = null,
    val salary: String = "",
    val invite: WorkerInvite? = null,
    val isSaving: Boolean = false,
    val hasError: Boolean = false,
) {
    fun toNewWorker(): NewWorker? {
        if (name.isBlank()) return null
        val amount = period?.let { salary.toMoneyOrNull() ?: return null }
        return NewWorker(name = name, jobTitle = jobTitle, salary = amount, salaryPeriod = period)
    }
}

internal sealed interface InviteAction {
    data class NameChanged(val value: String) : InviteAction
    data class JobChanged(val value: String) : InviteAction
    data class PeriodChanged(val period: PayPeriod?) : InviteAction
    data class SalaryChanged(val value: String) : InviteAction
    data object CreateCode : InviteAction
    data object Done : InviteAction
    data object Back : InviteAction
}
