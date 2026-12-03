package kg.barakat.core.data.profile

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kg.barakat.core.model.AppLanguage
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.koin.core.annotation.Single

@Single(binds = [ProfileRepository::class])
internal class SupabaseProfileRepository(private val client: SupabaseClient) : ProfileRepository {

    override suspend fun saveLanguage(language: AppLanguage) {
        val userId = client.auth.currentUserOrNull()?.id ?: return
        client.from("profiles").upsert(ProfileLanguageDto(userId, language.dbValue))
    }
}

@Serializable
private data class ProfileLanguageDto(
    @SerialName("user_id") val userId: String,
    val lang: String,
)

private val AppLanguage.dbValue: String
    get() = when (this) {
        AppLanguage.UzCyrl -> "uz_cyrl"
        AppLanguage.UzLatn -> "uz_latn"
        AppLanguage.Ru -> "ru"
    }
