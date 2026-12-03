package kg.barakat.core.common.format

import kg.barakat.core.model.Money
import kg.barakat.core.model.Qty
import kotlin.math.abs

private const val GROUP_SEPARATOR = ' '
private const val DECIMAL_SEPARATOR = ','
private const val MINUS = '−'

fun Money.formatSom(): String {
    val som = roundHalfUp(tiyin, Money.TIYIN_PER_SOM)
    val sign = if (som < 0) MINUS.toString() else ""
    return sign + abs(som).grouped()
}

fun Money.formatSigned(): String = when {
    tiyin > 0 -> "+" + formatSom()
    else -> formatSom()
}

fun Qty.formatAmount(maxFractionDigits: Int = 1): String =
    formatScaled(milli, Qty.MILLI_PER_UNIT, maxFractionDigits)

fun Money.formatSomFraction(maxFractionDigits: Int = 1): String =
    formatScaled(tiyin, Money.TIYIN_PER_SOM, maxFractionDigits)

private fun formatScaled(value: Long, unit: Long, maxFractionDigits: Int): String {
    val scale = (1..maxFractionDigits).fold(1L) { acc, _ -> acc * 10 }
    val scaled = roundHalfUp(value * scale, unit)
    val whole = abs(scaled) / scale
    val fraction = (abs(scaled) % scale).toString()
        .padStart(maxFractionDigits, '0')
        .trimEnd('0')
    val sign = if (scaled < 0) MINUS.toString() else ""
    return buildString {
        append(sign)
        append(whole.grouped())
        if (fraction.isNotEmpty()) append(DECIMAL_SEPARATOR).append(fraction)
    }
}

private fun roundHalfUp(value: Long, divisor: Long): Long {
    val rounded = (abs(value) + divisor / 2) / divisor
    return if (value < 0) -rounded else rounded
}

private fun Long.grouped(): String =
    toString().reversed().chunked(3).joinToString(GROUP_SEPARATOR.toString()).reversed()
