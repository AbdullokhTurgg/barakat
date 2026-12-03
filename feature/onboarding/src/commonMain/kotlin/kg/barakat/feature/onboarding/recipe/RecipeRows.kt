package kg.barakat.feature.onboarding.recipe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kg.barakat.core.designsystem.component.IconBadge
import kg.barakat.core.designsystem.component.OperationRow
import kg.barakat.core.designsystem.component.RowTone
import kg.barakat.core.designsystem.component.Stepper
import kg.barakat.core.designsystem.component.cardShadow
import kg.barakat.core.designsystem.resources.ic_package
import kg.barakat.core.model.StockComponent
import kg.barakat.feature.onboarding.items.baseAmount
import kg.barakat.feature.onboarding.items.purchaseUnitName
import org.jetbrains.compose.resources.vectorResource
import kg.barakat.core.designsystem.resources.Res as DesignRes

@Composable
internal fun ActiveRecipeRow(
    row: RecipeRow,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(BarakatRadius.md)
    Column(
        verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
        modifier = modifier
            .fillMaxWidth()
            .cardShadow(shape)
            .background(BarakatColors.Card, shape)
            .padding(Barakat.spacing.s4),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
        ) {
            IconBadge(icon = vectorResource(DesignRes.drawable.ic_package), tone = RowTone.In)
            Column {
                Text(
                    text = row.component.name,
                    style = Barakat.type.body.copy(fontWeight = FontWeight.SemiBold),
                    color = BarakatColors.Ink,
                )
                Text(
                    text = componentPack(row.component),
                    style = Barakat.type.caption,
                    color = BarakatColors.InkMuted,
                )
            }
        }
        Stepper(
            value = baseAmount(row.qty, row.component.baseUnit),
            onDecrement = onDecrement,
            onIncrement = onIncrement,
        )
    }
}

@Composable
internal fun RecipeRowItem(row: RecipeRow, onClick: () -> Unit) {
    OperationRow(
        icon = vectorResource(DesignRes.drawable.ic_package),
        tone = RowTone.Neutral,
        title = row.component.name,
        subtitle = componentPack(row.component),
        amount = baseAmount(row.qty, row.component.baseUnit),
        onClick = onClick,
    )
}

@Composable
private fun componentPack(component: StockComponent): String {
    val unit = component.purchaseUnit?.let { purchaseUnitName(it) }
    val size = component.baseUnitsPerPurchaseUnit?.let { baseAmount(it, component.baseUnit) }
    return listOfNotNull(unit, size).joinToString(" · ")
}
