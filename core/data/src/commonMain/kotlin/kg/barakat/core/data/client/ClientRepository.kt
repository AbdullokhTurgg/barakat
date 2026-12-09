package kg.barakat.core.data.client

import kg.barakat.core.model.Client
import kg.barakat.core.model.NewClient
import kotlinx.coroutines.flow.Flow

interface ClientRepository {
    val created: Flow<Client>

    suspend fun clients(): Result<List<Client>>

    suspend fun create(client: NewClient): Result<Client>
}
