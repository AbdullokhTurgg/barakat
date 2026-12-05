package kg.barakat.core.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import org.koin.core.annotation.Single

@Single(binds = [Navigator::class])
internal class AppNavigator : Navigator {

    private val stacks = mutableStateMapOf<Route, SnapshotStateList<Route>>()
    private var startRoot: Route by mutableStateOf(OnboardingRoute.Splash)
    private var currentRoot: Route by mutableStateOf(OnboardingRoute.Splash)

    init {
        resetTo(OnboardingRoute.Splash)
    }

    override val backStack: List<Route>
        get() = when (currentRoot) {
            startRoot -> stackOf(startRoot)
            else -> stackOf(startRoot) + stackOf(currentRoot)
        }

    override val currentTopLevel: TopLevelRoute?
        get() = currentRoot as? TopLevelRoute

    override fun navigate(route: Route) {
        when (route) {
            is TopLevelRoute -> {
                stacks.getOrPut(route) { mutableStateListOf(route) }
                currentRoot = route
            }
            else -> stackOf(currentRoot) += route
        }
    }

    override fun back() {
        val stack = stackOf(currentRoot)
        when {
            stack.size > 1 -> stack.removeAt(stack.lastIndex)
            currentRoot != startRoot -> currentRoot = startRoot
        }
    }

    override fun replaceTop(route: Route) {
        val stack = stackOf(currentRoot)
        if (stack.size > 1) stack[stack.lastIndex] = route else stack += route
    }

    override fun resetTo(route: Route) {
        if (stacks.keys == setOf(route) && stacks[route] == listOf(route)) return
        stacks.clear()
        stacks[route] = mutableStateListOf(route)
        startRoot = route
        currentRoot = route
    }

    private fun stackOf(root: Route): SnapshotStateList<Route> = stacks.getValue(root)
}
