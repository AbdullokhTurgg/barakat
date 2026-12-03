package kg.barakat

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.data.settings.LanguageRepository
import kg.barakat.core.designsystem.BarakatTheme
import kg.barakat.core.model.AppLanguage
import kg.barakat.di.BarakatApp
import kg.barakat.locale.LocalAppLocale
import kg.barakat.navigation.AppNavDisplay
import kg.barakat.start.AppStartViewModel
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.plugin.module.dsl.koinConfiguration

@Composable
fun App() {
    KoinApplication(configuration = koinConfiguration<BarakatApp>()) {
        koinViewModel<AppStartViewModel>()
        LocalizedContent {
            BarakatTheme {
                AppNavDisplay()
            }
        }
    }
}

@Composable
private fun LocalizedContent(
    repository: LanguageRepository = koinInject(),
    content: @Composable () -> Unit,
) {
    val language by repository.language.collectAsStateWithLifecycle()
    val tag = (language ?: AppLanguage.Default).tag
    CompositionLocalProvider(LocalAppLocale provides tag) {
        key(tag) { content() }
    }
}
