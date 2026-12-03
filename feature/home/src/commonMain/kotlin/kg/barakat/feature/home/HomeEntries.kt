package kg.barakat.feature.home

import androidx.navigation3.runtime.EntryProviderScope
import kg.barakat.core.designsystem.component.ScreenStub
import kg.barakat.core.navigation.FeatureEntries
import kg.barakat.core.navigation.HomeRoute
import org.koin.core.annotation.Named
import org.koin.core.annotation.Single

@Single(binds = [FeatureEntries::class])
@Named("home")
internal class HomeEntries : FeatureEntries {
    override fun EntryProviderScope<Any>.register() {
        entry<HomeRoute.OwnerHome> { ScreenStub("H1") }
        entry<HomeRoute.ProfitBreakdown> { ScreenStub("H2") }
        entry<HomeRoute.Operations> { ScreenStub("H3") }
        entry<HomeRoute.TraderHome> { ScreenStub("T1") }
        entry<HomeRoute.WorkerHome> { ScreenStub("W1") }
    }
}
