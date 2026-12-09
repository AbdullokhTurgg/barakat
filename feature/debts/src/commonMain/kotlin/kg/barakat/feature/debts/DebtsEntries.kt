package kg.barakat.feature.debts

import androidx.navigation3.runtime.EntryProviderScope
import kg.barakat.core.designsystem.component.ScreenStub
import kg.barakat.core.navigation.DebtsRoute
import kg.barakat.core.navigation.FeatureEntries
import kg.barakat.core.navigation.TopLevelEntryMetadata
import kg.barakat.feature.debts.newclient.NewClientRoute
import org.koin.core.annotation.Named
import org.koin.core.annotation.Single

@Single(binds = [FeatureEntries::class])
@Named("debts")
internal class DebtsEntries : FeatureEntries {
    override fun EntryProviderScope<Any>.register() {
        entry<DebtsRoute.Debtors>(metadata = TopLevelEntryMetadata) { ScreenStub("D1") }
        entry<DebtsRoute.DebtorCard> { ScreenStub("D2") }
        entry<DebtsRoute.Repayment> { ScreenStub("D3") }
        entry<DebtsRoute.NewClient> { NewClientRoute() }
    }
}
