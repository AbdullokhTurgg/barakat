package kg.barakat.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kg.barakat.core.designsystem.Barakat

@Composable
fun ChipFlow(modifier: Modifier = Modifier, content: @Composable FlowRowScope.() -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s2),
        verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s2),
        modifier = modifier,
        content = content,
    )
}
