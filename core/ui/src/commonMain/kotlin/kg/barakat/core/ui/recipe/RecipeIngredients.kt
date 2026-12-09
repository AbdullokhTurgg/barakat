package kg.barakat.core.ui.recipe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kg.barakat.core.designsystem.component.CardList
import kg.barakat.core.designsystem.component.cardShadow
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

@Composable
fun RecipeIngredients(
    rows: ImmutableList<RecipeRow>,
    activeId: String?,
    onActivate: (String) -> Unit,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
) {
    rows.firstOrNull { it.component.id == activeId }?.let { active ->
        ActiveRecipeRow(
            row = active,
            onIncrement = { onIncrement(active.component.id) },
            onDecrement = { onDecrement(active.component.id) },
        )
    }
    val others = rows.filter { it.component.id != activeId }.toImmutableList()
    if (others.isNotEmpty()) {
        CardList(items = others) { row ->
            RecipeRowItem(row = row, onClick = { onActivate(row.component.id) })
        }
    }
}

@Composable
fun UnitCostCard(label: String, amount: String) {
    val shape = RoundedCornerShape(BarakatRadius.md)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .cardShadow(shape)
            .background(BarakatColors.Card, shape)
            .padding(Barakat.spacing.s4),
    ) {
        Text(text = label, style = Barakat.type.label, color = BarakatColors.InkMuted)
        Text(text = amount, style = Barakat.type.amount, color = BarakatColors.Ink)
    }
}
