package kg.barakat.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius

private val ValueStyle = TextStyle(fontSize = 34.sp, lineHeight = 40.sp, textAlign = TextAlign.End)
private val SymbolStyle = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.SemiBold)

@Composable
fun QuantityInput(
    value: String,
    unit: String,
    onValueChange: (String) -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val valueStyle = Barakat.type.amountHero.merge(ValueStyle).copy(color = BarakatColors.Ink)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
        modifier = modifier.fillMaxWidth(),
    ) {
        StepSymbol(symbol = "−", onClick = onDecrement)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.weight(1f),
        ) {
            BasicTextField(
                value = value,
                onValueChange = { input -> onValueChange(input.filter(Char::isQuantityChar)) },
                singleLine = true,
                textStyle = valueStyle,
                cursorBrush = SolidColor(BarakatColors.Emerald500),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .widthIn(min = 24.dp)
                    .width(IntrinsicSize.Max),
            )
            Text(text = " $unit", style = valueStyle)
        }
        StepSymbol(symbol = "+", onClick = onIncrement)
    }
}

@Composable
private fun StepSymbol(symbol: String, onClick: () -> Unit) {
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
private fun QuantityInputPreview() = PreviewSurface {
    QuantityInput(
        value = "120",
        unit = "шт",
        onValueChange = {},
        onDecrement = {},
        onIncrement = {},
    )
}

private fun Char.isQuantityChar() = isDigit() || this == ',' || this == '.'
