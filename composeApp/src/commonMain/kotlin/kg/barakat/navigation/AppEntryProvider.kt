package kg.barakat.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.entryProvider
import kg.barakat.core.navigation.FeatureEntries
import org.koin.compose.getKoin

@Composable
fun rememberAppEntryProvider(): (Any) -> NavEntry<Any> {
    val koin = getKoin()
    return remember(koin) {
        val features = koin.getAll<FeatureEntries>()
        entryProvider {
            features.forEach { feature -> with(feature) { register() } }
        }
    }
}
