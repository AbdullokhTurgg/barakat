package kg.barakat.core.model

enum class AppLanguage(val tag: String) {
    UzCyrl("uz-Cyrl"),
    UzLatn("uz-Latn"),
    Ru("ru"),
    ;

    companion object {
        val Default = UzCyrl

        fun fromTag(tag: String?): AppLanguage? = entries.firstOrNull { it.tag == tag }
    }
}
