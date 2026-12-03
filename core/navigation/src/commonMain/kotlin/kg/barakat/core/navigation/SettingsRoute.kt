package kg.barakat.core.navigation

import kotlinx.serialization.Serializable

sealed interface SettingsRoute : Route {
    @Serializable data object Settings : SettingsRoute
    @Serializable data object Workers : SettingsRoute
    @Serializable data object Journal : SettingsRoute
}
