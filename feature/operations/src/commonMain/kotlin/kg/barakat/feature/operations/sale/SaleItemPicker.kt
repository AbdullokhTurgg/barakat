package kg.barakat.feature.operations.sale

import androidx.compose.runtime.Composable
import kg.barakat.core.designsystem.component.CardList
import kg.barakat.core.designsystem.component.OperationRow
import kg.barakat.core.designsystem.component.RowTone
import kg.barakat.core.designsystem.resources.Res
import kg.barakat.core.designsystem.resources.ic_package
import kg.barakat.core.model.SaleItem
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun SaleItemPicker(items: ImmutableList<SaleItem>, onSelect: (SaleItem) -> Unit) {
    val icon = vectorResource(Res.drawable.ic_package)
    CardList(items = items) { item ->
        OperationRow(
            icon = icon,
            tone = RowTone.In,
            title = item.name,
            subtitle = stockLabel(item),
            amount = item.retailPrice?.let { moneyLabel(it) },
            onClick = { onSelect(item) },
        )
    }
}
