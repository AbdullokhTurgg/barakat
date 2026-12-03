package kg.barakat.core.designsystem.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kg.barakat.core.designsystem.resources.Res
import kg.barakat.core.designsystem.resources.ic_plus
import org.jetbrains.compose.resources.vectorResource

enum class BarakatButtonStyle(internal val container: Color, internal val content: Color) {
    Primary(BarakatColors.Gold500, BarakatColors.Gold900),
    Secondary(BarakatColors.Emerald100, BarakatColors.Emerald900),
    Surface(BarakatColors.Card, BarakatColors.Ink),
    Ghost(Color.Transparent, BarakatColors.Emerald700),
}

private fun Modifier.buttonShadow(style: BarakatButtonStyle, shape: Shape): Modifier =
    when (style) {
        BarakatButtonStyle.Primary -> ctaShadow(shape)
        BarakatButtonStyle.Surface -> cardShadow(shape)
        else -> this
    }

@Composable
fun BarakatButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: BarakatButtonStyle = BarakatButtonStyle.Primary,
    icon: ImageVector? = null,
    iconTint: Color = style.content,
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(BarakatRadius.md)
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = style.container,
            contentColor = style.content,
        ),
        contentPadding = PaddingValues(horizontal = Barakat.spacing.s5),
        modifier = modifier
            .then(if (enabled) Modifier.buttonShadow(style, shape) else Modifier)
            .defaultMinSize(minHeight = Barakat.spacing.tapMin),
    ) {
        icon?.let {
            Icon(
                imageVector = it,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(Barakat.spacing.s2))
        }
        Text(text = text, style = Barakat.type.button)
    }
}

@Preview
@Composable
private fun BarakatButtonPreview() = PreviewSurface {
    val plus = vectorResource(Res.drawable.ic_plus)
    BarakatButton(text = "Новая продажа", icon = plus, onClick = {})
    BarakatButton(
        text = "Сканировать QR-код",
        style = BarakatButtonStyle.Secondary,
        onClick = {},
    )
    BarakatButton(
        text = "Добавить свою позицию",
        style = BarakatButtonStyle.Ghost,
        icon = plus,
        onClick = {},
    )
}
