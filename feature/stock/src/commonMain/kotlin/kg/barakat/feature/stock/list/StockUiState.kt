package kg.barakat.feature.stock.list

import androidx.compose.runtime.Immutable
import kg.barakat.core.model.ItemKind
import kg.barakat.core.model.StockRow
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

internal enum class StockFilter { All, Raw, Goods, Low }

@Immutable
internal data class StockUiState(
    val rows: ImmutableList<StockRow> = persistentListOf(),
    val query: String = "",
    val filter: StockFilter = StockFilter.All,
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
) {
    val lowCount: Int get() = rows.count(StockRow::isLow)

    val visibleRows: ImmutableList<StockRow>
        get() = rows
            .filter { it.name.contains(query.trim(), ignoreCase = true) }
            .filter(filter::matches)
            .toImmutableList()
}

private fun StockFilter.matches(row: StockRow): Boolean = when (this) {
    StockFilter.All -> true
    StockFilter.Raw -> row.kind == ItemKind.Raw
    StockFilter.Goods -> row.kind != ItemKind.Raw
    StockFilter.Low -> row.isLow
}

internal sealed interface StockAction {
    data object Refresh : StockAction
    data class QueryChanged(val value: String) : StockAction
    data class FilterChanged(val filter: StockFilter) : StockAction
    data class Open(val itemId: String) : StockAction
    data object Add : StockAction
    data object Receipt : StockAction
}
