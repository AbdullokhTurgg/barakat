package kg.barakat.core.model

import kotlin.jvm.JvmInline

@JvmInline
value class Money(val tiyin: Long) : Comparable<Money> {
    operator fun plus(other: Money) = Money(tiyin + other.tiyin)
    operator fun minus(other: Money) = Money(tiyin - other.tiyin)
    operator fun unaryMinus() = Money(-tiyin)
    override fun compareTo(other: Money) = tiyin.compareTo(other.tiyin)

    companion object {
        const val TIYIN_PER_SOM = 100L
        val Zero = Money(0)

        fun som(value: Long) = Money(value * TIYIN_PER_SOM)
    }
}
