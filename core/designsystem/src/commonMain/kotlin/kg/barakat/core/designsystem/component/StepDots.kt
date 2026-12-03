package kg.barakat.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kg.barakat.core.designsystem.BarakatColors

@Composable
fun StepDots(count: Int, current: Int, modifier: Modifier = Modifier) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = modifier) {
        repeat(count) { index ->
            val done = index < current
            Box(
                Modifier
                    .size(width = if (done) 28.dp else 18.dp, height = 6.dp)
                    .background(
                        color = if (done) BarakatColors.Emerald700 else BarakatColors.Line,
                        shape = RoundedCornerShape(3.dp),
                    ),
            )
        }
    }
}

@Preview
@Composable
private fun StepDotsPreview() = PreviewSurface {
    StepDots(count = 6, current = 3)
}
