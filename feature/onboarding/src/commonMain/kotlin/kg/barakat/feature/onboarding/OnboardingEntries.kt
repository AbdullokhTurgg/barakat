package kg.barakat.feature.onboarding

import androidx.navigation3.runtime.EntryProviderScope
import kg.barakat.core.designsystem.component.ScreenStub
import kg.barakat.core.navigation.FeatureEntries
import kg.barakat.core.navigation.OnboardingRoute
import kg.barakat.feature.onboarding.language.LanguageRoute
import org.koin.core.annotation.Named
import org.koin.core.annotation.Single

@Single(binds = [FeatureEntries::class])
@Named("onboarding")
internal class OnboardingEntries : FeatureEntries {
    override fun EntryProviderScope<Any>.register() {
        entry<OnboardingRoute.Language> { LanguageRoute() }
        entry<OnboardingRoute.Login> { ScreenStub("O2") }
        entry<OnboardingRoute.BusinessName> { ScreenStub("O3") }
        entry<OnboardingRoute.BusinessType> { ScreenStub("O4") }
        entry<OnboardingRoute.Items> { ScreenStub("O5") }
        entry<OnboardingRoute.Recipe> { ScreenStub("O6") }
        entry<OnboardingRoute.Service> { ScreenStub("O6s") }
        entry<OnboardingRoute.Expenses> { ScreenStub("O7") }
        entry<OnboardingRoute.Invite> { ScreenStub("O8") }
        entry<OnboardingRoute.Ready> { ScreenStub("O9") }
        entry<OnboardingRoute.WorkerLogin> { ScreenStub("W0") }
    }
}
