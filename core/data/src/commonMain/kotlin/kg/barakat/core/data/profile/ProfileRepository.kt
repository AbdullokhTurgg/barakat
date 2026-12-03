package kg.barakat.core.data.profile

import kg.barakat.core.model.AppLanguage

interface ProfileRepository {
    suspend fun saveLanguage(language: AppLanguage)
}
