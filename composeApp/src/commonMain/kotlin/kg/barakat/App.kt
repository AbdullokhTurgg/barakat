package kg.barakat

import androidx.compose.runtime.Composable
import kg.barakat.core.designsystem.BarakatTheme
import kg.barakat.di.BarakatApp
import kg.barakat.navigation.AppNavDisplay
import org.koin.compose.KoinApplication
import org.koin.plugin.module.dsl.koinConfiguration

@Composable
fun App() {
    KoinApplication(configuration = koinConfiguration<BarakatApp>()) {
        BarakatTheme {
            AppNavDisplay()
        }
    }
}
