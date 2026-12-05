package kg.barakat.core.common.time

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

val BusinessTimeZone: TimeZone = TimeZone.of("Asia/Bishkek")

fun businessToday(): LocalDate = Clock.System.now().toLocalDateTime(BusinessTimeZone).date
