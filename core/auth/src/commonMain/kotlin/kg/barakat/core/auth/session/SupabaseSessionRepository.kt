package kg.barakat.core.auth.session

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kg.barakat.core.data.membership.MembershipRepository
import kg.barakat.core.model.Membership
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNot
import kotlinx.coroutines.flow.map
import org.koin.core.annotation.Single

@Single(binds = [SessionRepository::class])
internal class SupabaseSessionRepository(
    private val client: SupabaseClient,
    private val memberships: MembershipRepository,
) : SessionRepository {

    override val isSignedIn: Flow<Boolean> = client.auth.sessionStatus
        .filterNot { it is SessionStatus.Initializing }
        .map { it !is SessionStatus.NotAuthenticated }
        .distinctUntilChanged()

    override val isAnonymous: Boolean
        get() = client.auth.currentUserOrNull()?.isAnonymous == true

    override suspend fun membership(): Membership? = memberships.current(refresh = true)
}
