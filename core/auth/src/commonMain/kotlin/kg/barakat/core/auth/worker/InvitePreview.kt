package kg.barakat.core.auth.worker

data class InvitePreview(
    val businessName: String,
    val ownerName: String?,
    val workerName: String,
    val isFirstLogin: Boolean,
)
