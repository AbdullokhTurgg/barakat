package kg.barakat.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

private val CurrencyStyle = SpanStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold)

@Immutable
data class HeroCell(val label: String, val value: String)

@Composable
fun HeroAmount(
    label: String,
    amount: String,
    currency: String,
    modifier: Modifier = Modifier,
    cells: ImmutableList<HeroCell> = persistentListOf(),
    onClick: (() -> Unit)? = null,
    badge: (@Composable () -> Unit)? = null,
) {
    val shape = RoundedCornerShape(BarakatRadius.lg)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(BarakatColors.Emerald700)
            .then(onClick?.let { Modifier.clickable(onClick = it) } ?: Modifier),
    ) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 18.dp, y = (-18).dp)
                .size(120.dp)
                .background(BarakatColors.Emerald500.copy(alpha = 0.35f), CircleShape),
        )
        Column(Modifier.padding(Barakat.spacing.s5)) {
            Text(text = label, style = Barakat.type.label, color = BarakatColors.OnBrandMuted)
            Text(
                text = buildAnnotatedString {
                    append(amount)
                    withStyle(CurrencyStyle) { append(" $currency") }
                },
                style = Barakat.type.amountHero,
                color = BarakatColors.OnBrand,
                modifier = Modifier.padding(top = Barakat.spacing.s1, bottom = Barakat.spacing.s2),
            )
            badge?.invoke()
            if (cells.isNotEmpty()) HeroCells(cells)
        }
    }
}

@Composable
private fun HeroCells(cells: ImmutableList<HeroCell>) {
    Spacer(Modifier.height(Barakat.spacing.s4))
    HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
    Row(
        horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s4),
        modifier = Modifier.padding(top = Barakat.spacing.s4),
    ) {
        cells.forEach { cell ->
            Column(Modifier.weight(1f)) {
                Text(
                    text = cell.label,
                    style = Barakat.type.caption,
                    color = BarakatColors.OnBrandMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = cell.value,
                    style = Barakat.type.body.copy(fontWeight = FontWeight.SemiBold),
                    color = BarakatColors.OnBrand,
                    maxLines = 1,
                )
            }
        }
    }
}

@Preview
@Composable
private fun HeroAmountPreview() = PreviewSurface {
    HeroAmount(
        label = "Чистая прибыль сегодня",
        amount = "1 017",
        currency = "сом",
        cells = persistentListOf(
            HeroCell("Выручка", "3 000"),
            HeroCell("Себестоимость", "−750"),
            HeroCell("Расходы", "−1 233"),
        ),
        badge = { Pill(text = "+12% ко вчера", tone = PillTone.Gold) },
    )
}
