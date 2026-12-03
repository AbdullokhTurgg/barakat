package kg.barakat.core.data.item

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kg.barakat.core.data.membership.MembershipRepository
import kg.barakat.core.data.remote.toDecimal
import kg.barakat.core.model.ItemKind
import kg.barakat.core.model.NewRecipeItem
import kg.barakat.core.model.NewStockItem
import kg.barakat.core.model.StockComponent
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

    override suspend fun components(kinds: Set<ItemKind>): Result<List<StockComponent>> =
        runCatching {
            client.from("items")
                .select(Columns.raw(ComponentDto.COLUMNS)) {
                    filter {
                        eq("business_id", memberships.requireBusinessId())
                        eq("is_archived", false)
                        isIn("kind", kinds.map { it.dbValue })
                    }
                    order("created_at", Order.ASCENDING)
                }
                .decodeList<ComponentDto>()
                .map(ComponentDto::toComponent)
        }

    override suspend fun createRecipeItem(item: NewRecipeItem): Result<String> = runCatching {
        val businessId = memberships.requireBusinessId()
        val insert = RecipeItemInsertDto(
            businessId = businessId,
            name = item.name.trim(),
            kind = item.kind.dbValue,
            retailPrice = item.retailPrice?.toDecimal(),
        )
        val itemId = client.from("items")
            .insert(insert) { select(Columns.list("id")) }
            .decodeSingle<IdDto>()
            .id
        if (item.lines.isNotEmpty()) {
            val lines = item.lines.map { line ->
                RecipeLineDto(businessId, itemId, line.componentId, line.qty.toDecimal())
            }
            client.from("recipe_lines").insert(lines)
        }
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
