package kg.barakat.feature.onboarding.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.component.BrandMark

@Composable
internal fun SplashScreen() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(BarakatColors.Surface),
    ) {
        BrandMark(size = 96.dp)
    }
}
