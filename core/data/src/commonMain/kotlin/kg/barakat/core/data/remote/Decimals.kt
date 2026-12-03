package kg.barakat.core.data.remote

import kg.barakat.core.model.Money
import kg.barakat.core.model.Qty
import kotlin.math.abs

internal fun Money.toDecimal(): String = decimal(tiyin, 2)

internal fun Qty.toDecimal(): String = decimal(milli, 3)

private fun decimal(scaled: Long, digits: Int): String {
    val divisor = (1..digits).fold(1L) { acc, _ -> acc * 10 }
    val sign = if (scaled < 0) "-" else ""
    val whole = abs(scaled) / divisor
    val fraction = (abs(scaled) % divisor).toString().padStart(digits, '0')
    return "$sign$whole.$fraction"
}
