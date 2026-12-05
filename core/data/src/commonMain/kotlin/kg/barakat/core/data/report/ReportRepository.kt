package kg.barakat.core.data.report

import kg.barakat.core.model.DaySummary
import kotlinx.datetime.LocalDate

interface ReportRepository {
    suspend fun daySummary(day: LocalDate): Result<DaySummary>
}
