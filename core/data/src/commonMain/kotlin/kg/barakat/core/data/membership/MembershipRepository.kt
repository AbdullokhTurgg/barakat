package kg.barakat.core.data.membership

import kg.barakat.core.model.Membership

interface MembershipRepository {
    suspend fun current(refresh: Boolean = false): Membership?

    suspend fun requireBusinessId(): String
}
