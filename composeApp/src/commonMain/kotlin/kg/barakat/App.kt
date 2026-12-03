package kg.barakat

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kg.barakat.core.designsystem.BarakatTheme

@Composable
fun App() {
    BarakatTheme {
        Surface(modifier = Modifier.fillMaxSize()) {}
    }
}
