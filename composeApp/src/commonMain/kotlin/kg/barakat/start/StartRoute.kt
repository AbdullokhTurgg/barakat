package kg.barakat.start

import kg.barakat.core.model.BusinessType
import kg.barakat.core.model.Membership
import kg.barakat.core.model.Role
import kg.barakat.core.navigation.HomeRoute
import kg.barakat.core.navigation.OnboardingRoute
import kg.barakat.core.navigation.Route

internal fun signedOutRoute(languageChosen: Boolean): Route =
    if (languageChosen) OnboardingRoute.Login else OnboardingRoute.Language

internal fun signedInRoute(membership: Membership?, isAnonymous: Boolean): Route = when {
    membership == null && isAnonymous -> OnboardingRoute.WorkerLogin
    membership == null -> OnboardingRoute.BusinessName
    membership.role == Role.Worker -> HomeRoute.WorkerHome
    membership.businessType == BusinessType.Trade -> HomeRoute.TraderHome
    else -> HomeRoute.OwnerHome
}
