package kg.barakat.core.data.business

import kg.barakat.core.model.BusinessSummary
import kg.barakat.core.model.BusinessType

interface BusinessRepository {
    suspend fun create(name: String, city: String, type: BusinessType): Result<String>

    suspend fun summary(): Result<BusinessSummary>
}
