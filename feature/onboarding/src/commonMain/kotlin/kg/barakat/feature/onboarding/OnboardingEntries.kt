package kg.barakat.feature.onboarding

import androidx.navigation3.runtime.EntryProviderScope
import kg.barakat.core.navigation.FeatureEntries
import kg.barakat.core.navigation.OnboardingRoute
import kg.barakat.feature.onboarding.business.BusinessNameRoute
import kg.barakat.feature.onboarding.business.BusinessTypeRoute
import kg.barakat.feature.onboarding.expenses.ExpensesRoute
import kg.barakat.feature.onboarding.invite.InviteRoute
import kg.barakat.feature.onboarding.items.ItemsRoute
import kg.barakat.feature.onboarding.recipe.RecipeMode
import kg.barakat.feature.onboarding.ready.ReadyRoute
import kg.barakat.feature.onboarding.recipe.RecipeRoute
import kg.barakat.feature.onboarding.language.LanguageRoute
import kg.barakat.feature.onboarding.login.LoginRoute
import kg.barakat.feature.onboarding.pinlock.PinLockRoute
import kg.barakat.feature.onboarding.splash.SplashScreen
import kg.barakat.feature.onboarding.worker.WorkerLoginRoute
import org.koin.core.annotation.Named
import org.koin.core.annotation.Single

@Single(binds = [FeatureEntries::class])
@Named("onboarding")
internal class OnboardingEntries : FeatureEntries {
    override fun EntryProviderScope<Any>.register() {
        entry<OnboardingRoute.Splash> { SplashScreen() }
        entry<OnboardingRoute.Language> { LanguageRoute() }
        entry<OnboardingRoute.Login> { LoginRoute() }
        entry<OnboardingRoute.BusinessName> { BusinessNameRoute() }
        entry<OnboardingRoute.BusinessType> { route -> BusinessTypeRoute(route) }
        entry<OnboardingRoute.Items> { ItemsRoute() }
        entry<OnboardingRoute.Recipe> { RecipeRoute(RecipeMode.Product) }
        entry<OnboardingRoute.Service> { RecipeRoute(RecipeMode.Service) }
        entry<OnboardingRoute.Expenses> { ExpensesRoute() }
        entry<OnboardingRoute.Invite> { InviteRoute() }
        entry<OnboardingRoute.Ready> { ReadyRoute() }
        entry<OnboardingRoute.WorkerLogin> { WorkerLoginRoute() }
        entry<OnboardingRoute.PinLock> { PinLockRoute() }
    }
}
