package kg.barakat.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatTheme

@Composable
internal fun PreviewSurface(content: @Composable ColumnScope.() -> Unit) = BarakatTheme {
    Column(
        verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
        modifier = Modifier
            .background(BarakatColors.Surface)
            .padding(Barakat.spacing.s4),
        content = content,
    )
}
