package kg.barakat.core.data.membership

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kg.barakat.core.model.Membership
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.koin.core.annotation.Single

@Single(binds = [MembershipRepository::class])
internal class SupabaseMembershipRepository(
    private val client: SupabaseClient,
) : MembershipRepository {

    private val mutex = Mutex()
    private var cached: Membership? = null

    override suspend fun current(refresh: Boolean): Membership? = mutex.withLock {
        if (refresh || cached == null) cached = load()
        cached
    }

    override suspend fun requireBusinessId(): String =
        checkNotNull(current()?.businessId) { "No business for the current user" }

    private suspend fun load(): Membership? {
        val userId = client.auth.currentUserOrNull()?.id ?: return null
        return client.from("members")
            .select(Columns.raw(MembershipDto.COLUMNS)) {
                filter {
                    eq("user_id", userId)
                    eq("is_active", true)
                }
                limit(1)
            }
            .decodeSingleOrNull<MembershipDto>()
            ?.toMembership()
    }
}
