package kg.barakat.core.auth.pin

interface PinStore {
    val hasPin: Boolean

    fun save(pin: String)

    fun verify(pin: String): Boolean

    fun clear()
}
