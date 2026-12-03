package kg.barakat.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kg.barakat.core.designsystem.resources.Res
import kg.barakat.core.designsystem.resources.ic_package
import org.jetbrains.compose.resources.vectorResource

private val SelectedContainer = Color(0xFFF7FCFA)
private val TitleStyle = TextStyle(fontSize = 17.sp, lineHeight = 23.sp)

@Composable
fun ChoiceCard(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
) {
    val shape = RoundedCornerShape(BarakatRadius.md)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .cardShadow(shape)
            .clip(shape)
            .background(if (selected) SelectedContainer else BarakatColors.Card)
            .border(2.dp, if (selected) BarakatColors.Emerald500 else Color.Transparent, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(Barakat.spacing.s4),
    ) {
        icon?.let { ChoiceIcon(it) }
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = Barakat.type.heading.merge(TitleStyle),
                color = BarakatColors.Ink,
            )
            subtitle?.let {
                Text(
                    text = it,
                    style = Barakat.type.label.copy(fontWeight = FontWeight.Normal),
                    color = BarakatColors.InkMuted,
                )
            }
        }
        RadioMark(selected)
    }
}

@Composable
private fun ChoiceIcon(icon: ImageVector) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(52.dp)
            .background(BarakatColors.Emerald100, RoundedCornerShape(14.dp)),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = BarakatColors.Emerald700,
            modifier = Modifier.size(28.dp),
        )
    }
}

@Composable
private fun RadioMark(selected: Boolean) {
    Box(
        Modifier
            .size(24.dp)
            .border(
                width = if (selected) 7.dp else 2.dp,
                color = if (selected) BarakatColors.Emerald500 else BarakatColors.Line,
                shape = CircleShape,
            ),
    )
}

@Preview
@Composable
private fun ChoiceCardPreview() = PreviewSurface {
    val icon = vectorResource(Res.drawable.ic_package)
    ChoiceCard(
        title = "Я произвожу",
        subtitle = "Пекарня, цех, кондитерская",
        icon = icon,
        selected = true,
        onClick = {},
    )
    ChoiceCard(
        title = "Я торгую",
        subtitle = "Магазин, точка на базаре",
        icon = icon,
        selected = false,
        onClick = {},
    )
    ChoiceCard(title = "Русский", selected = false, onClick = {})
}
