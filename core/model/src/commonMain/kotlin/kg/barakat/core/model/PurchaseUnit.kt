package kg.barakat.core.model

sealed interface PurchaseUnit {
    val key: String

    enum class Preset(override val key: String) : PurchaseUnit {
        Bag("bag"),
        Pack("pack"),
        Box("box"),
        Canister("canister"),
        Crate("crate"),
        Bottle("bottle"),
        Piece("piece"),
    }

    data class Custom(val name: String) : PurchaseUnit {
        override val key: String get() = name
    }

    companion object {
        fun fromKey(key: String): PurchaseUnit =
            Preset.entries.firstOrNull { it.key == key } ?: Custom(key)
    }
}
