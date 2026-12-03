package kg.barakat.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.resources.Res
import kg.barakat.core.designsystem.resources.ic_arrow_in
import kg.barakat.core.designsystem.resources.ic_clock
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.vectorResource

enum class RowTone(
    internal val container: Color,
    internal val content: Color,
    internal val amount: Color,
) {
    In(BarakatColors.Emerald100, BarakatColors.Emerald700, BarakatColors.Emerald500),
    Out(BarakatColors.Danger100, BarakatColors.Danger500, BarakatColors.Danger500),
    Neutral(BarakatColors.Surface, BarakatColors.InkMuted, BarakatColors.Ink),
    Gold(BarakatColors.Gold100, BarakatColors.Gold900, BarakatColors.Ink),
}

@Composable
fun OperationRow(
    icon: ImageVector,
    tone: RowTone,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    amount: String? = null,
    onClick: (() -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .then(onClick?.let { Modifier.clickable(onClick = it) } ?: Modifier)
            .padding(vertical = Barakat.spacing.s2),
    ) {
        IconBadge(icon = icon, container = tone.container, content = tone.content)
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = Barakat.type.body.copy(fontWeight = FontWeight.SemiBold),
                color = BarakatColors.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(text = subtitle, style = Barakat.type.caption, color = BarakatColors.InkMuted)
        }
        amount?.let {
            Text(
                text = it,
                style = Barakat.type.body.copy(fontWeight = FontWeight.Bold),
                color = tone.amount,
                maxLines = 1,
            )
        }
    }
}

@Preview
@Composable
private fun OperationRowPreview() = PreviewSurface {
    CardList(items = persistentListOf(RowTone.In, RowTone.Gold)) { tone ->
        when (tone) {
            RowTone.In -> OperationRow(
                icon = vectorResource(Res.drawable.ic_arrow_in),
                tone = tone,
                title = "Продажа · Хлеб 300 шт",
                subtitle = "14:20 · Шерзод",
                amount = "+3 000",
            )
            else -> OperationRow(
                icon = vectorResource(Res.drawable.ic_clock),
                tone = tone,
                title = "В долг · Азиз ака",
                subtitle = "Вернуть до 10 декабря",
                amount = "1 200",
            )
        }
    }
}

@Composable
fun IconBadge(icon: ImageVector, tone: RowTone, modifier: Modifier = Modifier) {
    IconBadge(icon = icon, container = tone.container, content = tone.content, modifier = modifier)
}
