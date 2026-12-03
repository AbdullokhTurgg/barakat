package kg.barakat.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

private val SegmentTextStyle = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold)

@Composable
fun SegmentedControl(
    options: ImmutableList<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .fillMaxWidth()
            .background(BarakatColors.Line, RoundedCornerShape(BarakatRadius.md))
            .padding(4.dp)
            .selectableGroup(),
    ) {
        options.forEachIndexed { index, option ->
            Segment(
                text = option,
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun Segment(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(12.dp)
    Text(
        text = text,
        textAlign = TextAlign.Center,
        color = if (selected) BarakatColors.Emerald700 else BarakatColors.InkMuted,
        style = Barakat.type.label.merge(SegmentTextStyle),
        modifier = modifier
            .then(if (selected) Modifier.cardShadow(shape) else Modifier)
            .clip(shape)
            .then(if (selected) Modifier.background(BarakatColors.Card) else Modifier)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 12.dp),
    )
}

@Preview
@Composable
private fun SegmentedControlPreview() = PreviewSurface {
    SegmentedControl(
        options = persistentListOf("Сразу", "В долг", "Частично"),
        selectedIndex = 1,
        onSelect = {},
    )
    SegmentedControl(
        options = persistentListOf("В розницу · 10 сом", "Оптом · 8 сом"),
        selectedIndex = 0,
        onSelect = {},
    )
}
