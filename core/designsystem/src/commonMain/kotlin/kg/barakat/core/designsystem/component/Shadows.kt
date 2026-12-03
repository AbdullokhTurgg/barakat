package kg.barakat.core.designsystem.component

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import kg.barakat.core.designsystem.BarakatColors

private val CtaShadowColor = Color(red = 196, green = 132, blue = 10)

fun Modifier.cardShadow(shape: Shape): Modifier = shadow(
    elevation = 6.dp,
    shape = shape,
    ambientColor = BarakatColors.Ink.copy(alpha = 0.05f),
    spotColor = BarakatColors.Ink.copy(alpha = 0.05f),
)

fun Modifier.ctaShadow(shape: Shape): Modifier = shadow(
    elevation = 10.dp,
    shape = shape,
    ambientColor = CtaShadowColor.copy(alpha = 0.3f),
    spotColor = CtaShadowColor.copy(alpha = 0.3f),
)
