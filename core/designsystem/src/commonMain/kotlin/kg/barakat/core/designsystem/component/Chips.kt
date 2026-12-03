package kg.barakat.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

private val ChipTextStyle = TextStyle(lineHeight = 18.sp)

@Composable
fun Chips(
    options: ImmutableList<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s2),
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(vertical = Barakat.spacing.s1)
            .selectableGroup(),
    ) {
        options.forEachIndexed { index, option ->
            Chip(text = option, selected = index == selectedIndex, onClick = { onSelect(index) })
        }
    }
}

@Composable
fun Chip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(BarakatRadius.pill)
    val container = if (selected) BarakatColors.Emerald700 else BarakatColors.Card
    Text(
        text = text,
        color = if (selected) Color.White else BarakatColors.InkMuted,
        style = Barakat.type.label.merge(ChipTextStyle),
        modifier = modifier
            .cardShadow(shape)
            .clip(shape)
            .background(container)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

@Preview
@Composable
private fun ChipsPreview() = PreviewSurface {
    Chips(
        options = persistentListOf("Все 24", "Сырьё", "Продукция", "Мало 1"),
        selectedIndex = 0,
        onSelect = {},
    )
}
