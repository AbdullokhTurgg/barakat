package kg.barakat.core.data.item

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kg.barakat.core.data.membership.MembershipRepository
import kg.barakat.core.data.remote.toDecimal
import kg.barakat.core.model.NewStockItem
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import org.koin.core.annotation.Single

@Single(binds = [ItemRepository::class])
internal class SupabaseItemRepository(
    private val client: SupabaseClient,
    private val memberships: MembershipRepository,
) : ItemRepository {

    override suspend fun createStockItem(item: NewStockItem): Result<String> = runCatching {
        val businessId = memberships.requireBusinessId()
        val itemId = client.from("items")
            .insert(item.toInsertDto(businessId)) { select(Columns.list("id")) }
            .decodeSingle<IdDto>()
            .id
        client.from("item_costs").insert(
            ItemCostDto(itemId, businessId, item.purchasePrice.toDecimal()),
        )
        if (item.onHand.isPositive) receiveInitialStock(businessId, itemId, item)
        itemId
    }

    private suspend fun receiveInitialStock(
        businessId: String,
        itemId: String,
        item: NewStockItem,
    ) {
        val operation = buildJsonObject {
            put("business_id", businessId)
            put("type", "receipt")
            put("supplier_paid", true)
            putJsonArray("lines") {
                addJsonObject {
                    put("item_id", itemId)
                    put("qty", item.onHandInBaseUnits.toDecimal())
                    put("unit_price", item.purchasePrice.toDecimal())
                }
            }
        }
        client.postgrest.rpc("create_operation", buildJsonObject { put("p", operation) })
    }
}
