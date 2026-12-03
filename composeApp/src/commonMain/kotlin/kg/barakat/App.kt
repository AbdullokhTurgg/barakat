package kg.barakat

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kg.barakat.core.designsystem.BarakatTheme

// Root of the app. DI and navigation are added in the next steps of stage 1.
@Composable
fun App() {
    BarakatTheme {
        Surface(modifier = Modifier.fillMaxSize()) {}
    }
}
