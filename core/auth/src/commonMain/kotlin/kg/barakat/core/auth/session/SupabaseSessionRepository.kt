package kg.barakat.core.auth.session

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import kg.barakat.core.model.Membership
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

@Single(binds = [SessionRepository::class])
internal class SupabaseSessionRepository(private val client: SupabaseClient) : SessionRepository {

    override val isSignedIn: Flow<Boolean> = client.auth.sessionStatus
        .filterNot { it is SessionStatus.Initializing }
        .map { it !is SessionStatus.NotAuthenticated }
        .distinctUntilChanged()

    override val isAnonymous: Boolean
        get() = client.auth.currentUserOrNull()?.isAnonymous == true

    override suspend fun membership(): Membership? {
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
