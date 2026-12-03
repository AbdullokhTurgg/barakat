package kg.barakat.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius

enum class PillTone(internal val container: Color, internal val content: Color) {
    Gold(BarakatColors.Gold500, BarakatColors.Gold900),
    Up(BarakatColors.Emerald100, BarakatColors.Emerald900),
    Danger(BarakatColors.Danger100, BarakatColors.Danger500),
}

@Composable
fun Pill(text: String, tone: PillTone, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = tone.content,
        style = Barakat.type.caption.copy(fontWeight = FontWeight.SemiBold),
        modifier = modifier
            .background(tone.container, RoundedCornerShape(BarakatRadius.pill))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}

@Preview
@Composable
private fun PillPreview() = PreviewSurface {
    Pill(text = "+12% ко вчера", tone = PillTone.Gold)
    Pill(text = "1 заканчивается", tone = PillTone.Up)
    Pill(text = "1 просрочен", tone = PillTone.Danger)
}
