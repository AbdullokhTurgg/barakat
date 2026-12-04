package kg.barakat.core.auth.worker

interface WorkerAuthRepository {
    suspend fun preview(code: String): Result<InvitePreview>

    suspend fun login(code: String, pin: String): Result<Unit>

    suspend fun cancel()
}
