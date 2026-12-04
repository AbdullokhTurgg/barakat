package kg.barakat.core.auth.worker

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class InvitePreviewDto(
    @SerialName("business_name") val businessName: String,
    @SerialName("owner_name") val ownerName: String? = null,
    @SerialName("worker_name") val workerName: String,
    @SerialName("first_login") val firstLogin: Boolean,
) {
    fun toPreview() = InvitePreview(businessName, ownerName, workerName, firstLogin)
}

@Serializable
internal data class WorkerLoginDto(
    @SerialName("business_id") val businessId: String? = null,
    val error: String? = null,
)
