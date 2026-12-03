package kg.barakat.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import kg.barakat.core.navigation.Navigator
import org.koin.compose.koinInject

@Composable
fun AppNavDisplay(navigator: Navigator = koinInject()) {
    NavDisplay(
        backStack = navigator.backStack,
        onBack = navigator::back,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = rememberAppEntryProvider(),
    )
}
