package kg.barakat.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius

private val DigitStyle = TextStyle(fontSize = 34.sp, lineHeight = 40.sp)

@Composable
fun DigitCodeField(
    value: String,
    length: Int,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    masked: Boolean = false,
) {
    BasicTextField(
        value = value,
        onValueChange = { input -> onValueChange(input.filter(Char::isDigit).take(length)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = modifier,
        decorationBox = {
            if (masked) PinDots(filled = value.length, length = length)
            else DigitCells(value = value, length = length)
        },
    )
}

@Composable
private fun DigitCells(value: String, length: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s2),
        modifier = Modifier.fillMaxWidth(),
    ) {
        repeat(length) { index ->
            val shape = RoundedCornerShape(BarakatRadius.md)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(0.88f)
                    .cardShadow(shape)
                    .background(BarakatColors.Card, shape),
            ) {
                Text(
                    text = value.getOrNull(index)?.toString().orEmpty(),
                    style = Barakat.type.amountHero.merge(DigitStyle),
                    color = BarakatColors.Ink,
                )
            }
        }
    }
}

@Composable
private fun PinDots(filled: Int, length: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(
            space = Barakat.spacing.s5,
            alignment = Alignment.CenterHorizontally,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        repeat(length) { index ->
            val dot = Modifier.size(18.dp)
            Box(
                if (index < filled) dot.background(BarakatColors.Emerald700, CircleShape)
                else dot.border(2.dp, BarakatColors.Line, CircleShape),
            )
        }
    }
}

@Preview
@Composable
private fun DigitCodeFieldPreview() = PreviewSurface {
    var code by remember { mutableStateOf("4829") }
    DigitCodeField(value = code, length = 6, onValueChange = { code = it })
    DigitCodeField(value = "12", length = 4, masked = true, onValueChange = {})
}
