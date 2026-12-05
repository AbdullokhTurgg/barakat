package kg.barakat.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.component.BottomNav
import kg.barakat.core.designsystem.component.BottomNavItem
import kg.barakat.core.navigation.Navigator
import kg.barakat.core.navigation.TopLevelRoute
import kg.barakat.core.navigation.popTransition
import kg.barakat.core.navigation.pushTransition
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.koinInject

@Composable
fun AppNavDisplay(navigator: Navigator = koinInject()) {
    val backStack = navigator.backStack
    val tabs = backStack.firstOrNull()
        ?.let(::ownerTabsFor)
        ?.takeIf { backStack.last() is TopLevelRoute }
    Column(
        Modifier
            .fillMaxSize()
            .background(BarakatColors.Surface),
    ) {
        NavDisplay(
            backStack = backStack,
            onBack = navigator::back,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = rememberAppEntryProvider(),
            transitionSpec = { pushTransition() },
            popTransitionSpec = { popTransition() },
            predictivePopTransitionSpec = { popTransition() },
            modifier = Modifier.weight(1f),
        )
        tabs?.let {
            BottomNav(
                items = tabs.map {
                    BottomNavItem(stringResource(it.label), vectorResource(it.icon))
                }.toImmutableList(),
                selectedIndex = tabs.indexOfFirst { it.route == navigator.currentTopLevel },
                onSelect = { navigator.navigate(tabs[it].route) },
            )
        }
    }
}
