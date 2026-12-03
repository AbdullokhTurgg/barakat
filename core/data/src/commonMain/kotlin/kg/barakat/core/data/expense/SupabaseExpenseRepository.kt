package kg.barakat.core.data.expense

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kg.barakat.core.data.membership.MembershipRepository
import kg.barakat.core.data.remote.toDecimal
import kg.barakat.core.model.ExpenseCategory
import kg.barakat.core.model.NewExpense
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.koin.core.annotation.Single
import kotlin.time.Clock

@Single(binds = [ExpenseRepository::class])
internal class SupabaseExpenseRepository(
    private val client: SupabaseClient,
    private val memberships: MembershipRepository,
) : ExpenseRepository {

    override suspend fun createMonthly(expense: NewExpense): Result<Unit> = runCatching {
        val today = Clock.System.now().toLocalDateTime(BusinessTimeZone).date
        val insert = ExpenseInsertDto(
            businessId = memberships.requireBusinessId(),
            title = expense.title.trim(),
            category = expense.category.dbValue,
            amount = expense.monthlyAmount.toDecimal(),
            startsOn = today.toString(),
        )
        client.from("expenses").insert(insert)
        Unit
    }
}

private val BusinessTimeZone = TimeZone.of("Asia/Bishkek")

@Serializable
private data class ExpenseInsertDto(
    @SerialName("business_id") val businessId: String,
    val title: String,
    val category: String,
    val amount: String,
    val period: String = "monthly",
    @SerialName("starts_on") val startsOn: String,
)

private val ExpenseCategory.dbValue: String
    get() = name.lowercase()
