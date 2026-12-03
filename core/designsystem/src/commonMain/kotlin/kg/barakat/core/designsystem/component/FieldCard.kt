package kg.barakat.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kg.barakat.core.designsystem.resources.Res
import kg.barakat.core.designsystem.resources.ic_chevron_right
import kg.barakat.core.designsystem.resources.ic_package
import kg.barakat.core.designsystem.resources.ic_users
import org.jetbrains.compose.resources.vectorResource

private val ValueStyle = TextStyle(
    fontSize = 17.sp,
    lineHeight = 24.sp,
    fontWeight = FontWeight.SemiBold,
)

@Composable
fun FieldCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val shape = RoundedCornerShape(BarakatRadius.md)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .cardShadow(shape)
            .clip(shape)
            .background(BarakatColors.Card)
            .then(onClick?.let { Modifier.clickable(onClick = it) } ?: Modifier)
            .padding(horizontal = Barakat.spacing.s4, vertical = Barakat.spacing.s3),
    ) {
        leading?.invoke()
        Column(Modifier.weight(1f)) {
            Text(text = label, style = Barakat.type.caption, color = BarakatColors.InkMuted)
            Text(
                text = value,
                style = Barakat.type.body.merge(ValueStyle),
                color = BarakatColors.Ink,
            )
        }
        trailing?.invoke()
    }
}

@Composable
fun ChevronRight(modifier: Modifier = Modifier) {
    Icon(
        imageVector = vectorResource(Res.drawable.ic_chevron_right),
        contentDescription = null,
        tint = BarakatColors.InkMuted,
        modifier = modifier.size(20.dp),
    )
}

@Preview
@Composable
private fun FieldCardPreview() = PreviewSurface {
    FieldCard(
        label = "Товар",
        value = "Хлеб",
        leading = {
            IconBadge(
                icon = vectorResource(Res.drawable.ic_package),
                container = RowTone.In.container,
                content = RowTone.In.content,
            )
        },
        trailing = {
            Text(text = "420 шт", style = Barakat.type.label, color = BarakatColors.InkMuted)
        },
    )
    FieldCard(
        label = "Клиент",
        value = "Азиз ака",
        leading = {
            IconBadge(
                icon = vectorResource(Res.drawable.ic_users),
                container = RowTone.Gold.container,
                content = RowTone.Gold.content,
            )
        },
        trailing = { ChevronRight() },
        onClick = {},
    )
}
