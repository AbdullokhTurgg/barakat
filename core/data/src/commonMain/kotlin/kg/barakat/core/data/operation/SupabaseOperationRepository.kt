package kg.barakat.core.data.operation

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kg.barakat.core.data.item.dbValue
import kg.barakat.core.data.membership.MembershipRepository
import kg.barakat.core.data.remote.toDecimal
import kg.barakat.core.data.remote.toMoney
import kg.barakat.core.data.remote.toQty
import kg.barakat.core.model.BaseUnit
import kg.barakat.core.model.Money
import kg.barakat.core.model.NewProduction
import kg.barakat.core.model.NewReceipt
import kg.barakat.core.model.NewSale
import kg.barakat.core.model.OperationError
import kg.barakat.core.model.OperationException
import kg.barakat.core.model.PriceType
import kg.barakat.core.model.ProductionItem
import kg.barakat.core.model.Qty
import kg.barakat.core.model.RecipeLine
import kg.barakat.core.model.SaleItem
import kg.barakat.core.model.SalePayment
import kg.barakat.core.model.SaleSummary
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import org.koin.core.annotation.Single

@Single(binds = [OperationRepository::class])
internal class SupabaseOperationRepository(
    private val client: SupabaseClient,
    private val memberships: MembershipRepository,
) : OperationRepository {

    override suspend fun saleItems(): Result<List<SaleItem>> = runCatching {
        val businessId = memberships.requireBusinessId()
        val stock = client.postgrest
            .rpc("get_stock", buildJsonObject { put("p_business", businessId) })
            .decodeList<StockRowDto>()
            .associate { it.itemId to it.qty.toQty() }
        client.from("items")
            .select(Columns.raw(SaleItemDto.COLUMNS)) {
                filter {
                    eq("business_id", businessId)
                    eq("is_archived", false)
                    isIn("kind", listOf("product", "goods"))
                }
                order("name", Order.ASCENDING)
            }
            .decodeList<SaleItemDto>()
            .map { dto ->
                SaleItem(
                    id = dto.id,
                    name = dto.name,
                    baseUnit = BaseUnit.entries.first { it.dbValue == dto.baseUnit },
                    saleUnitSize = dto.saleUnitSize.toQty(),
                    retailPrice = dto.retailPrice?.toMoney(),
                    wholesalePrice = dto.wholesalePrice?.toMoney(),
                    stock = stock[dto.id] ?: Qty.Zero,
                )
            }
    }

    override suspend fun createSale(sale: NewSale): Result<String> = operationCall {
        val operation = buildJsonObject {
            put("business_id", memberships.requireBusinessId())
            put("type", "sale")
            when (val payment = sale.payment) {
                SalePayment.Paid -> put("payment_mode", "paid")
                is SalePayment.Credit -> {
                    put("client_id", payment.clientId)
                    payment.dueDate?.let { put("due_date", it.toString()) }
                    if (payment.paidNow > Money.Zero) {
                        put("payment_mode", "partial")
                        put("paid_amount", payment.paidNow.toDecimal())
                    } else {
                        put("payment_mode", "credit")
                    }
                }
            }
            putJsonArray("lines") {
                addJsonObject {
                    put("item_id", sale.itemId)
                    put("qty", sale.baseQty.toDecimal())
                    put("price_type", sale.priceType.dbValue)
                }
            }
        }
        client.postgrest.rpc("create_operation", buildJsonObject { put("p", operation) })
            .decodeAs<String>()
    }

    override suspend fun saleSummary(operationId: String): Result<SaleSummary> = runCatching {
        val sale = client.from("operations")
            .select(Columns.raw(SaleSummaryDto.COLUMNS)) { filter { eq("id", operationId) } }
            .decodeSingle<SaleSummaryDto>()
        val line = sale.lines.first()
        SaleSummary(
            itemName = line.items.name,
            baseUnit = BaseUnit.entries.first { it.dbValue == line.items.baseUnit },
            qty = line.qty.toQty(),
            total = sale.totalAmount.toMoney(),
            paid = sale.paidAmount.toMoney(),
            clientName = sale.clients?.name,
            stockAfter = stockOf(line.itemId),
        )
    }

    override suspend fun createReceipt(receipt: NewReceipt): Result<String> = operationCall {
        val operation = buildJsonObject {
            put("business_id", memberships.requireBusinessId())
            put("type", "receipt")
            put("supplier_paid", receipt.supplierPaid)
            putJsonArray("lines") {
                addJsonObject {
                    put("item_id", receipt.itemId)
                    put("qty", receipt.baseQty.toDecimal())
                    receipt.unitPrice?.let { put("unit_price", it.toDecimal()) }
                }
            }
        }
        client.postgrest.rpc("create_operation", buildJsonObject { put("p", operation) })
            .decodeAs<String>()
    }

    override suspend fun productionItems(): Result<List<ProductionItem>> = runCatching {
        client.from("items")
            .select(Columns.raw(ProductionItemDto.COLUMNS)) {
                filter {
                    eq("business_id", memberships.requireBusinessId())
                    eq("is_archived", false)
                    eq("kind", "product")
                }
                order("name", Order.ASCENDING)
            }
            .decodeList<ProductionItemDto>()
            .map { dto ->
                ProductionItem(
                    id = dto.id,
                    name = dto.name,
                    baseUnit = BaseUnit.entries.first { it.dbValue == dto.baseUnit },
                    saleUnitSize = dto.saleUnitSize.toQty(),
                    recipeYield = dto.recipeYield.toQty(),
                    recipe = dto.recipe.map { RecipeLine(it.componentId, it.qty.toQty()) },
                )
            }
    }

    override suspend fun createProduction(production: NewProduction): Result<String> =
        operationCall {
            val operation = buildJsonObject {
                put("business_id", memberships.requireBusinessId())
                put("type", "production")
                putJsonArray("lines") {
                    addJsonObject {
                        put("item_id", production.itemId)
                        put("qty", production.baseQty.toDecimal())
                    }
                }
            }
            client.postgrest.rpc("create_operation", buildJsonObject { put("p", operation) })
                .decodeAs<String>()
        }

    private suspend fun stockOf(itemId: String): Qty = client.postgrest
        .rpc("get_stock", buildJsonObject { put("p_business", memberships.requireBusinessId()) })
        .decodeList<StockRowDto>()
        .firstOrNull { it.itemId == itemId }
        ?.qty?.toQty() ?: Qty.Zero

    private inline fun <T> operationCall(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (error: PostgrestRestException) {
        Result.failure(OperationException(error.toOperationError()))
    } catch (error: HttpRequestException) {
        Result.failure(OperationException(OperationError.Network))
    }
}

private fun PostgrestRestException.toOperationError(): OperationError {
    if ("not_enough_stock" !in message.orEmpty()) return OperationError.Other
    val stock = details?.asObject()?.get("stock")?.jsonPrimitive?.content
    return OperationError.NotEnoughStock(stock?.toQty() ?: Qty.Zero)
}

private fun JsonElement.asObject(): JsonObject? = this as? JsonObject
    ?: runCatching { Json.parseToJsonElement(jsonPrimitive.content).jsonObject }.getOrNull()

private val PriceType.dbValue: String
    get() = name.lowercase()
