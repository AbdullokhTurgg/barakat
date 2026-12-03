package kg.barakat.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kg.barakat.core.designsystem.resources.Res
import kg.barakat.core.designsystem.resources.ic_package
import kg.barakat.core.designsystem.resources.ic_users
import org.jetbrains.compose.resources.vectorResource

@Composable
fun StatTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    iconContainer: Color = BarakatColors.Emerald100,
    iconContent: Color = BarakatColors.Emerald700,
    onClick: (() -> Unit)? = null,
    badge: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(BarakatRadius.md)
    Column(
        verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s2),
        modifier = modifier
            .cardShadow(shape)
            .clip(shape)
            .background(BarakatColors.Card)
            .then(onClick?.let { Modifier.clickable(onClick = it) } ?: Modifier)
            .padding(Barakat.spacing.s4),
    ) {
        IconBadge(icon = icon, container = iconContainer, content = iconContent)
        Text(text = label, style = Barakat.type.label, color = BarakatColors.InkMuted)
        Text(text = value, style = Barakat.type.amount, color = BarakatColors.Ink)
        badge?.invoke()
    }
}

@Composable
fun IconBadge(icon: ImageVector, container: Color, content: Color, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(40.dp)
            .background(container, RoundedCornerShape(BarakatRadius.sm)),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Preview
@Composable
private fun StatTilePreview() = PreviewSurface {
    Row(horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s3)) {
        StatTile(
            icon = vectorResource(Res.drawable.ic_users),
            label = "Должники",
            value = "4 200 сом",
            iconContainer = BarakatColors.Gold100,
            iconContent = BarakatColors.Gold900,
            badge = { Pill(text = "1 просрочен", tone = PillTone.Danger) },
            modifier = Modifier.weight(1f),
        )
        StatTile(
            icon = vectorResource(Res.drawable.ic_package),
            label = "Склад",
            value = "24 позиции",
            badge = { Pill(text = "1 заканчивается", tone = PillTone.Up) },
            modifier = Modifier.weight(1f),
        )
    }
}
