package kg.barakat.core.auth.session

import kg.barakat.core.model.Membership
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    val isSignedIn: Flow<Boolean>

    val isAnonymous: Boolean

    suspend fun membership(): Membership?
}
