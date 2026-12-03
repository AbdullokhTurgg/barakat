package kg.barakat.core.common.format

import kg.barakat.core.model.Money
import kg.barakat.core.model.Qty

fun String.toQtyOrNull(): Qty? = parseScaled(this, Qty.MILLI_PER_UNIT, digits = 3)?.let(::Qty)

fun String.toMoneyOrNull(): Money? =
    parseScaled(this, Money.TIYIN_PER_SOM, digits = 2)?.let(::Money)

private fun parseScaled(text: String, scale: Long, digits: Int): Long? {
    val normalized = text.filterNot { it.isWhitespace() }.replace(',', '.')
    if (normalized.isEmpty() || normalized.count { it == '.' } > 1) return null
    val whole = normalized.substringBefore('.').ifEmpty { "0" }
    val fraction = normalized.substringAfter('.', "").take(digits).padEnd(digits, '0')
    if (!whole.all(Char::isDigit) || !fraction.all(Char::isDigit)) return null
    return whole.toLongOrNull()?.let { it * scale + fraction.toLong() }
}
