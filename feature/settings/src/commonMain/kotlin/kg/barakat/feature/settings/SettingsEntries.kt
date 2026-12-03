package kg.barakat.feature.settings

import androidx.navigation3.runtime.EntryProviderScope
import kg.barakat.core.designsystem.component.ScreenStub
import kg.barakat.core.navigation.FeatureEntries
import kg.barakat.core.navigation.SettingsRoute
import org.koin.core.annotation.Named
import org.koin.core.annotation.Single

@Single(binds = [FeatureEntries::class])
@Named("settings")
internal class SettingsEntries : FeatureEntries {
    override fun EntryProviderScope<Any>.register() {
        entry<SettingsRoute.Settings> { ScreenStub("N1") }
        entry<SettingsRoute.Workers> { ScreenStub("N2") }
        entry<SettingsRoute.Journal> { ScreenStub("N3") }
    }
}
