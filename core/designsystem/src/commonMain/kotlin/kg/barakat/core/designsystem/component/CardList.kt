package kg.barakat.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kotlinx.collections.immutable.ImmutableList

@Composable
fun <T> CardList(
    items: ImmutableList<T>,
    modifier: Modifier = Modifier,
    itemContent: @Composable (T) -> Unit,
) {
    val shape = RoundedCornerShape(BarakatRadius.md)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .cardShadow(shape)
            .clip(shape)
            .background(BarakatColors.Card)
            .padding(horizontal = Barakat.spacing.s4),
    ) {
        items.forEachIndexed { index, item ->
            if (index > 0) HorizontalDivider(color = BarakatColors.Line)
            itemContent(item)
        }
    }
}
