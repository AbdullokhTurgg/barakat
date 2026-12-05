package kg.barakat.core.data.membership

import kg.barakat.core.model.BusinessType
import kg.barakat.core.model.Membership
import kg.barakat.core.model.Role
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class MembershipDto(
    @SerialName("business_id") val businessId: String,
    val role: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("businesses") val business: BusinessDto,
) {
    @Serializable
    data class BusinessDto(val type: String, val name: String)

    fun toMembership() = Membership(
        businessId = businessId,
        businessName = business.name,
        displayName = displayName,
        role = if (role == "owner") Role.Owner else Role.Worker,
        businessType = when (business.type) {
            "service" -> BusinessType.Service
            "trade" -> BusinessType.Trade
            else -> BusinessType.Production
        },
    )

    companion object {
        const val COLUMNS = "business_id, role, display_name, businesses(type, name)"
    }
}
