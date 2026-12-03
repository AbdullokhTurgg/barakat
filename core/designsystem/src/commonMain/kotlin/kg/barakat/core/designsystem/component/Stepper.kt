package kg.barakat.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius

private const val MINUS = "−"

private val ValueStyle = TextStyle(fontSize = 34.sp, lineHeight = 40.sp, letterSpacing = 0.sp)

private val SymbolStyle = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.SemiBold)

@Composable
fun Stepper(
    value: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
    onValueClick: (() -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
        modifier = modifier.fillMaxWidth(),
    ) {
        StepButton(symbol = MINUS, onClick = onDecrement)
        Text(
            text = value,
            textAlign = TextAlign.Center,
            style = Barakat.type.amountHero.merge(ValueStyle),
            color = BarakatColors.Ink,
            modifier = Modifier
                .weight(1f)
                .then(onValueClick?.let { Modifier.clickable(onClick = it) } ?: Modifier),
        )
        StepButton(symbol = "+", onClick = onIncrement)
    }
}

@Composable
private fun StepButton(symbol: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(BarakatRadius.md)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(Barakat.spacing.tapMin)
            .clip(shape)
            .background(BarakatColors.Emerald100)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Text(
            text = symbol,
            color = BarakatColors.Emerald700,
            style = Barakat.type.body.merge(SymbolStyle),
        )
    }
}

@Preview
@Composable
private fun StepperPreview() = PreviewSurface {
    Stepper(value = "120 шт", onDecrement = {}, onIncrement = {})
}
