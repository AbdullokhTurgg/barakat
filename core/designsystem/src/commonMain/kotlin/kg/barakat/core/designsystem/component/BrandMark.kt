package kg.barakat.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.resources.Res
import kg.barakat.core.designsystem.resources.ic_wheat
import org.jetbrains.compose.resources.vectorResource

@Composable
fun BrandMark(modifier: Modifier = Modifier, size: Dp = 44.dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .background(BarakatColors.Emerald700, RoundedCornerShape(size / 4)),
    ) {
        Image(
            imageVector = vectorResource(Res.drawable.ic_wheat),
            contentDescription = null,
            modifier = Modifier.size(size * 0.55f),
        )
    }
}

@Preview
@Composable
private fun BrandMarkPreview() = PreviewSurface {
    BrandMark(size = 96.dp)
    BrandMark()
}
