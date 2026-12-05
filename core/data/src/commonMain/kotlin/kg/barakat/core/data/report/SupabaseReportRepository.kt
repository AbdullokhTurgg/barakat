package kg.barakat.core.data.report

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kg.barakat.core.data.membership.MembershipRepository
import kg.barakat.core.data.remote.DecimalString
import kg.barakat.core.data.remote.toMoney
import kg.barakat.core.model.DaySummary
import kotlinx.datetime.LocalDate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.koin.core.annotation.Single

@Single(binds = [ReportRepository::class])
internal class SupabaseReportRepository(
    private val client: SupabaseClient,
    private val memberships: MembershipRepository,
) : ReportRepository {

    override suspend fun daySummary(day: LocalDate): Result<DaySummary> = runCatching {
        val params = buildJsonObject {
            put("p_business", memberships.requireBusinessId())
            put("p_day", day.toString())
        }
        client.postgrest.rpc("day_summary", params)
            .decodeList<DaySummaryDto>()
            .first()
            .toModel()
    }
}

@Serializable
private data class DaySummaryDto(
    @Serializable(DecimalString::class) val revenue: String,
    @Serializable(DecimalString::class) val cogs: String,
    @Serializable(DecimalString::class) @SerialName("writeoff_loss") val writeoffLoss: String,
    @Serializable(DecimalString::class) val salaries: String,
    @Serializable(DecimalString::class) @SerialName("other_expenses") val otherExpenses: String,
    @Serializable(DecimalString::class) @SerialName("net_profit") val netProfit: String,
    @SerialName("sales_count") val salesCount: Int,
    @Serializable(DecimalString::class) @SerialName("debts_given") val debtsGiven: String,
) {
    fun toModel() = DaySummary(
        revenue = revenue.toMoney(),
        costOfSales = cogs.toMoney(),
        writeOffLoss = writeoffLoss.toMoney(),
        salaries = salaries.toMoney(),
        otherExpenses = otherExpenses.toMoney(),
        netProfit = netProfit.toMoney(),
        salesCount = salesCount,
        debtsGiven = debtsGiven.toMoney(),
    )
}
