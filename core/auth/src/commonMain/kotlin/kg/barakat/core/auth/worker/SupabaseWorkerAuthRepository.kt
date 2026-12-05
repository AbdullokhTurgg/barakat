package kg.barakat.core.auth.worker

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.postgrest
import kg.barakat.core.auth.pin.PinStore
import kg.barakat.core.data.membership.MembershipRepository
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.koin.core.annotation.Single

@Single(binds = [WorkerAuthRepository::class])
internal class SupabaseWorkerAuthRepository(
    private val client: SupabaseClient,
    private val memberships: MembershipRepository,
    private val pinStore: PinStore,
) : WorkerAuthRepository {

    override suspend fun preview(code: String): Result<InvitePreview> = attempt {
        ensureAnonymousSession()
        client.postgrest.rpc("peek_invite", buildJsonObject { put("p_code", code) })
            .decodeList<InvitePreviewDto>()
            .firstOrNull()
            ?.toPreview()
            ?: throw WorkerAuthException(WorkerAuthError.InvalidCode)
    }

    override suspend fun login(code: String, pin: String): Result<Unit> = attempt {
        ensureAnonymousSession()
        val params = buildJsonObject {
            put("p_code", code)
            put("p_pin", pin)
        }
        val result = client.postgrest.rpc("worker_login", params)
            .decodeList<WorkerLoginDto>()
            .first()
        result.error?.let { throw WorkerAuthException(it.toWorkerAuthError()) }
        memberships.current(refresh = true)
        pinStore.save(pin)
    }

    override suspend fun cancel() {
        pinStore.clear()
        if (client.auth.currentUserOrNull()?.isAnonymous == true) client.auth.signOut()
    }

    private suspend fun ensureAnonymousSession() {
        if (client.auth.currentSessionOrNull() == null) client.auth.signInAnonymously()
    }

    private inline fun <T> attempt(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (error: WorkerAuthException) {
        Result.failure(error)
    } catch (error: RestException) {
        Result.failure(WorkerAuthException("${error.error} ${error.message}".toWorkerAuthError()))
    } catch (error: HttpRequestException) {
        Result.failure(WorkerAuthException(WorkerAuthError.Network))
    }
}

private fun String.toWorkerAuthError(): WorkerAuthError = when {
    "pin_wrong" in this -> WorkerAuthError.WrongPin
    "pin_locked" in this -> WorkerAuthError.PinLocked
    "too_many_attempts" in this -> WorkerAuthError.TooManyAttempts
    else -> WorkerAuthError.InvalidCode
}
