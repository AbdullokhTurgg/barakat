package kg.barakat.core.model

data class NewWorker(
    val name: String,
    val jobTitle: String?,
    val salary: Money?,
    val salaryPeriod: PayPeriod?,
)

data class WorkerInvite(val memberId: String, val code: String)
