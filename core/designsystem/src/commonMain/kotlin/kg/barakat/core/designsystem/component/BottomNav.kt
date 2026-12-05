package kg.barakat.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kg.barakat.core.designsystem.resources.Res
import kg.barakat.core.designsystem.resources.ic_chart
import kg.barakat.core.designsystem.resources.ic_home
import kg.barakat.core.designsystem.resources.ic_package
import kg.barakat.core.designsystem.resources.ic_users
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.vectorResource

private val TabLabelStyle = TextStyle(fontSize = 12.sp, lineHeight = 16.sp)

@Immutable
data class BottomNavItem(val label: String, val icon: ImageVector)

@Composable
fun BottomNav(
    items: ImmutableList<BottomNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().background(BarakatColors.Card)) {
        HorizontalDivider(color = BarakatColors.Line)
        Row(
            Modifier
                .navigationBarsPadding()
                .padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 12.dp),
        ) {
            items.forEachIndexed { index, item ->
                BottomNavTab(
                    item = item,
                    selected = index == selectedIndex,
                    onClick = { onSelect(index) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BottomNavTab(
    item: BottomNavItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val color by animateColorAsState(
        if (selected) BarakatColors.Emerald700 else BarakatColors.InkMuted,
    )
    val pill by animateColorAsState(if (selected) BarakatColors.Emerald100 else Color.Transparent)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = modifier.selectable(
            selected = selected,
            interactionSource = null,
            indication = null,
            role = Role.Tab,
            onClick = onClick,
        ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .background(color = pill, shape = RoundedCornerShape(BarakatRadius.pill))
                .padding(horizontal = 14.dp, vertical = 3.dp),
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp),
            )
        }
        Text(text = item.label, color = color, style = Barakat.type.label.merge(TabLabelStyle))
    }
}

@Preview
@Composable
private fun BottomNavPreview() = PreviewSurface {
    BottomNav(
        items = persistentListOf(
            BottomNavItem("Главная", vectorResource(Res.drawable.ic_home)),
            BottomNavItem("Склад", vectorResource(Res.drawable.ic_package)),
            BottomNavItem("Должники", vectorResource(Res.drawable.ic_users)),
            BottomNavItem("Отчёты", vectorResource(Res.drawable.ic_chart)),
        ),
        selectedIndex = 0,
        onSelect = {},
    )
}
