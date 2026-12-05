package kg.barakat.core.model

data class Membership(
    val businessId: String,
    val businessName: String,
    val role: Role,
    val displayName: String,
    val businessType: BusinessType,
)
