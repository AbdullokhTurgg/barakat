package kg.barakat.core.model

import kotlin.jvm.JvmInline

@JvmInline
value class Qty(val milli: Long) : Comparable<Qty> {
    operator fun plus(other: Qty) = Qty(milli + other.milli)
    operator fun minus(other: Qty) = Qty(milli - other.milli)
    operator fun times(factor: Long) = Qty(milli * factor)
    override fun compareTo(other: Qty) = milli.compareTo(other.milli)

    val isPositive: Boolean get() = milli > 0

    companion object {
        const val MILLI_PER_UNIT = 1_000L
        val Zero = Qty(0)

        fun of(value: Long) = Qty(value * MILLI_PER_UNIT)
    }
}
