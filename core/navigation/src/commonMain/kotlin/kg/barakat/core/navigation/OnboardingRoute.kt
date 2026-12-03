package kg.barakat.core.navigation

import kotlinx.serialization.Serializable

sealed interface OnboardingRoute : Route {
    @Serializable data object Splash : OnboardingRoute
    @Serializable data object Language : OnboardingRoute
    @Serializable data object Login : OnboardingRoute
    @Serializable data object BusinessName : OnboardingRoute
    @Serializable data object BusinessType : OnboardingRoute
    @Serializable data object Items : OnboardingRoute
    @Serializable data object Recipe : OnboardingRoute
    @Serializable data object Service : OnboardingRoute
    @Serializable data object Expenses : OnboardingRoute
    @Serializable data object Invite : OnboardingRoute
    @Serializable data object Ready : OnboardingRoute
    @Serializable data object WorkerLogin : OnboardingRoute
}
