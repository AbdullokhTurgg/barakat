package kg.barakat.core.data.business

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Count
import io.github.jan.supabase.postgrest.query.filter.PostgrestFilterBuilder
import kg.barakat.core.data.membership.MembershipRepository
import kg.barakat.core.model.BusinessSummary
import kg.barakat.core.model.BusinessType
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.koin.core.annotation.Single

@Single(binds = [BusinessRepository::class])
internal class SupabaseBusinessRepository(
    private val client: SupabaseClient,
    private val memberships: MembershipRepository,
) : BusinessRepository {

    override suspend fun create(name: String, city: String, type: BusinessType): Result<String> =
        runCatching {
            val params = buildJsonObject {
                put("p_name", name)
                put("p_type", type.dbValue)
                put("p_city", city)
                put("p_owner_name", ownerName())
            }
            client.postgrest.rpc("create_business", params).decodeAs<String>()
                .also { memberships.current(refresh = true) }
        }

    override suspend fun summary(): Result<BusinessSummary> = runCatching {
        val businessId = memberships.requireBusinessId()
        BusinessSummary(
            stockItems = count("items", businessId) { isIn("kind", listOf("raw", "goods")) },
            recipes = count("items", businessId) { isIn("kind", listOf("product", "service")) },
            expenses = count("expenses", businessId) { exact("deleted_at", null) },
            workers = count("members", businessId) { eq("role", "worker") },
        )
    }

    private suspend fun count(
        table: String,
        businessId: String,
        extra: PostgrestFilterBuilder.() -> Unit,
    ): Int = client.from(table)
        .select(Columns.list("business_id")) {
            head = true
            count(Count.EXACT)
            filter {
                eq("business_id", businessId)
                extra()
            }
        }
        .countOrNull()
        ?.toInt() ?: 0

    private fun ownerName(): String? {
        val metadata = client.auth.currentUserOrNull()?.userMetadata ?: return null
        return listOf("full_name", "name").firstNotNullOfOrNull { key ->
            metadata[key]?.jsonPrimitive?.contentOrNull
        }
    }
}

private val BusinessType.dbValue: String
    get() = when (this) {
        BusinessType.Production -> "production"
        BusinessType.Service -> "service"
        BusinessType.Trade -> "trade"
    }
