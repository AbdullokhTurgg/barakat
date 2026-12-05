package kg.barakat.core.designsystem.format

import androidx.compose.runtime.Composable
import kg.barakat.core.designsystem.resources.Res
import kg.barakat.core.designsystem.resources.day_month
import kg.barakat.core.designsystem.resources.month_1
import kg.barakat.core.designsystem.resources.month_10
import kg.barakat.core.designsystem.resources.month_11
import kg.barakat.core.designsystem.resources.month_12
import kg.barakat.core.designsystem.resources.month_2
import kg.barakat.core.designsystem.resources.month_3
import kg.barakat.core.designsystem.resources.month_4
import kg.barakat.core.designsystem.resources.month_5
import kg.barakat.core.designsystem.resources.month_6
import kg.barakat.core.designsystem.resources.month_7
import kg.barakat.core.designsystem.resources.month_8
import kg.barakat.core.designsystem.resources.month_9
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource

private val Months = listOf(
    Res.string.month_1, Res.string.month_2, Res.string.month_3, Res.string.month_4,
    Res.string.month_5, Res.string.month_6, Res.string.month_7, Res.string.month_8,
    Res.string.month_9, Res.string.month_10, Res.string.month_11, Res.string.month_12,
)

@Composable
fun dayMonthText(date: LocalDate): String =
    stringResource(Res.string.day_month, date.day, stringResource(Months[date.month.ordinal]))
