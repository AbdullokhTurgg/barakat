package kg.barakat.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.entryProvider
import org.koin.compose.getKoin
import org.koin.compose.navigation3.EntryProviderInstaller

@Composable
fun rememberAppEntryProvider(): (Any) -> NavEntry<Any> {
    val koin = getKoin()
    return remember(koin) {
        val installers = koin.getAll<EntryProviderInstaller>()
        entryProvider<Any>(fallback = { key -> NavEntry(key) { PlaceholderScreen(key) } }) {
            installers.forEach { install -> install(this) }
        }
    }
}
