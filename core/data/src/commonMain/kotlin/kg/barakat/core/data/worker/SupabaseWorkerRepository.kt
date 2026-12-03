package kg.barakat.core.data.worker

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import kg.barakat.core.data.membership.MembershipRepository
import kg.barakat.core.data.remote.toDecimal
import kg.barakat.core.model.NewWorker
import kg.barakat.core.model.WorkerInvite
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.koin.core.annotation.Single

@Single(binds = [WorkerRepository::class])
internal class SupabaseWorkerRepository(
    private val client: SupabaseClient,
    private val memberships: MembershipRepository,
) : WorkerRepository {

    override suspend fun invite(worker: NewWorker): Result<WorkerInvite> = runCatching {
        val params = buildJsonObject {
            put("p_business", memberships.requireBusinessId())
            put("p_display_name", worker.name.trim())
            put("p_job_title", worker.jobTitle?.trim()?.ifEmpty { null })
            put("p_salary", worker.salary?.toDecimal())
            put("p_period", worker.salaryPeriod?.name?.lowercase())
        }
        client.postgrest.rpc("create_invite", params)
            .decodeList<InviteDto>()
            .first()
            .let { WorkerInvite(memberId = it.memberId, code = it.code) }
    }
}

@Serializable
private data class InviteDto(
    @SerialName("member_id") val memberId: String,
    val code: String,
)
