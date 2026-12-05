package kg.barakat.core.data.stock

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kg.barakat.core.data.item.dbValue
import kg.barakat.core.data.membership.MembershipRepository
import kg.barakat.core.data.remote.DecimalString
import kg.barakat.core.data.remote.toQty
import kg.barakat.core.model.BaseUnit
import kg.barakat.core.model.ItemKind
import kg.barakat.core.model.StockRow
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.koin.core.annotation.Single

@Single(binds = [StockRepository::class])
internal class SupabaseStockRepository(
    private val client: SupabaseClient,
    private val memberships: MembershipRepository,
) : StockRepository {

    override suspend fun stock(): Result<List<StockRow>> = runCatching {
        val params = buildJsonObject { put("p_business", memberships.requireBusinessId()) }
        client.postgrest.rpc("get_stock", params)
            .decodeList<StockRowDto>()
            .map(StockRowDto::toModel)
    }
}

@Serializable
private data class StockRowDto(
    @SerialName("item_id") val itemId: String,
    val name: String,
    val kind: String,
    @SerialName("base_unit") val baseUnit: String,
    @Serializable(DecimalString::class) val qty: String,
    @Serializable(DecimalString::class)
    @SerialName("min_stock") val minStock: String? = null,
    @SerialName("is_low") val isLow: Boolean,
    @Serializable(DecimalString::class)
    @SerialName("avg_daily_use") val avgDailyUse: String? = null,
    @Serializable(DecimalString::class)
    @SerialName("days_left") val daysLeft: String? = null,
) {
    fun toModel() = StockRow(
        itemId = itemId,
        name = name,
        kind = ItemKind.entries.first { it.dbValue == kind },
        baseUnit = BaseUnit.entries.first { it.dbValue == baseUnit },
        qty = qty.toQty(),
        minStock = minStock?.toQty(),
        isLow = isLow,
        dailyUse = avgDailyUse?.toQty(),
        daysLeft = daysLeft?.substringBefore('.')?.toIntOrNull(),
    )
}
