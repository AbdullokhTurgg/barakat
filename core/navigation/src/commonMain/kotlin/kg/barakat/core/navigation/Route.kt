package kg.barakat.core.navigation

import androidx.navigation3.runtime.NavKey

sealed interface Route : NavKey

sealed interface TopLevelRoute : Route
