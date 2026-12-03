package kg.barakat.core.navigation

import androidx.navigation3.runtime.EntryProviderScope

fun interface FeatureEntries {
    fun EntryProviderScope<Any>.register()
}
