package kg.barakat.core.data.client

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kg.barakat.core.data.membership.MembershipRepository
import kg.barakat.core.model.Client
import kg.barakat.core.model.NewClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.koin.core.annotation.Single

@Single(binds = [ClientRepository::class])
internal class SupabaseClientRepository(
    private val client: SupabaseClient,
    private val memberships: MembershipRepository,
) : ClientRepository {

    private val createdClients = MutableSharedFlow<Client>(extraBufferCapacity = 1)
    override val created: Flow<Client> = createdClients.asSharedFlow()

    override suspend fun clients(): Result<List<Client>> = runCatching {
        client.from("clients")
            .select(Columns.list(ClientDto.COLUMNS)) {
                filter { eq("business_id", memberships.requireBusinessId()) }
                order("name", Order.ASCENDING)
            }
            .decodeList<ClientDto>()
            .map(ClientDto::toClient)
    }

    override suspend fun create(client: NewClient): Result<Client> = runCatching {
        val insert = ClientInsertDto(
            businessId = memberships.requireBusinessId(),
            name = client.name.trim(),
            phone = client.phone?.trim()?.ifEmpty { null },
            note = client.note?.trim()?.ifEmpty { null },
        )
        this.client.from("clients")
            .insert(insert) { select(Columns.list(ClientDto.COLUMNS)) }
            .decodeSingle<ClientDto>()
            .toClient()
            .also { createdClients.tryEmit(it) }
    }
}

@Serializable
private data class ClientDto(val id: String, val name: String, val phone: String? = null) {
    fun toClient() = Client(id = id, name = name, phone = phone)

    companion object {
        val COLUMNS = listOf("id", "name", "phone")
    }
}

@Serializable
private data class ClientInsertDto(
    @SerialName("business_id") val businessId: String,
    val name: String,
    val phone: String?,
    val note: String?,
)
