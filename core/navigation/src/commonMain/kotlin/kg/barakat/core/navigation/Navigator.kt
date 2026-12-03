package kg.barakat.core.navigation

interface Navigator {
    val backStack: List<Route>
    val currentTopLevel: TopLevelRoute?

    fun navigate(route: Route)
    fun back()
    fun resetTo(route: Route)
}
