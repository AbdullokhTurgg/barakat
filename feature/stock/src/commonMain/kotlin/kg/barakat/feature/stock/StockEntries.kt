package kg.barakat.feature.stock

import androidx.navigation3.runtime.EntryProviderScope
import kg.barakat.core.designsystem.component.ScreenStub
import kg.barakat.core.navigation.FeatureEntries
import kg.barakat.core.navigation.TopLevelEntryMetadata
import kg.barakat.core.navigation.StockRoute
import org.koin.core.annotation.Named
import org.koin.core.annotation.Single

@Single(binds = [FeatureEntries::class])
@Named("stock")
internal class StockEntries : FeatureEntries {
    override fun EntryProviderScope<Any>.register() {
        entry<StockRoute.Stock>(metadata = TopLevelEntryMetadata) { ScreenStub("S1") }
        entry<StockRoute.ItemCard> { ScreenStub("S2") }
        entry<StockRoute.ItemEdit> { ScreenStub("S3") }
    }
}
