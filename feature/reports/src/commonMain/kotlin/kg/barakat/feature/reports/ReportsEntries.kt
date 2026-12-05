package kg.barakat.feature.reports

import androidx.navigation3.runtime.EntryProviderScope
import kg.barakat.core.designsystem.component.ScreenStub
import kg.barakat.core.navigation.FeatureEntries
import kg.barakat.core.navigation.TopLevelEntryMetadata
import kg.barakat.core.navigation.ReportsRoute
import org.koin.core.annotation.Named
import org.koin.core.annotation.Single

@Single(binds = [FeatureEntries::class])
@Named("reports")
internal class ReportsEntries : FeatureEntries {
    override fun EntryProviderScope<Any>.register() {
        entry<ReportsRoute.Reports>(metadata = TopLevelEntryMetadata) { ScreenStub("R1") }
        entry<ReportsRoute.Expenses> { ScreenStub("E1") }
    }
}
