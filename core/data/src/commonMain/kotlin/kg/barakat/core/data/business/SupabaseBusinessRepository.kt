package kg.barakat.core.data.business

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kg.barakat.core.data.membership.MembershipRepository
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
