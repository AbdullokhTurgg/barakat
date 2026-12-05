package kg.barakat.feature.stock.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.BarakatButtonStyle
import kg.barakat.core.designsystem.component.CardList
import kg.barakat.core.designsystem.component.Chips
import kg.barakat.core.designsystem.component.SearchField
import kg.barakat.core.designsystem.component.TopBar
import kg.barakat.core.designsystem.resources.ic_plus
import kg.barakat.feature.stock.resources.Res
import kg.barakat.feature.stock.resources.stock_add
import kg.barakat.feature.stock.resources.stock_all
import kg.barakat.feature.stock.resources.stock_empty_hint
import kg.barakat.feature.stock.resources.stock_empty_title
import kg.barakat.feature.stock.resources.stock_goods
import kg.barakat.feature.stock.resources.stock_load_error
import kg.barakat.feature.stock.resources.stock_low_filter
import kg.barakat.feature.stock.resources.stock_raw
import kg.barakat.feature.stock.resources.stock_receipt
import kg.barakat.feature.stock.resources.stock_search
import kg.barakat.feature.stock.resources.stock_title
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel
import kg.barakat.core.designsystem.resources.Res as DesignRes

private val Filters = StockFilter.entries

@Composable
internal fun StockListRoute(viewModel: StockViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.onAction(StockAction.Refresh) }
    StockScreen(state = state, onAction = viewModel::onAction)
}

@Composable
internal fun StockScreen(state: StockUiState, onAction: (StockAction) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(BarakatColors.Surface)
            .statusBarsPadding(),
    ) {
        TopBar(title = stringResource(Res.string.stock_title))
        Column(
            verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Barakat.spacing.s4, vertical = Barakat.spacing.s2),
        ) {
            when {
                state.isLoading -> Unit
                state.hasError -> Hint(stringResource(Res.string.stock_load_error))
                state.rows.isEmpty() -> EmptyStock(onAdd = { onAction(StockAction.Add) })
                else -> StockList(state, onAction)
            }
        }
        if (state.rows.isNotEmpty()) StockActions(onAction)
    }
}

@Composable
private fun StockList(state: StockUiState, onAction: (StockAction) -> Unit) {
    SearchField(
        query = state.query,
        onQueryChange = { onAction(StockAction.QueryChanged(it)) },
        placeholder = stringResource(Res.string.stock_search),
    )
    Chips(
        options = persistentListOf(
            stringResource(Res.string.stock_all, state.rows.size),
            stringResource(Res.string.stock_raw),
            stringResource(Res.string.stock_goods),
            stringResource(Res.string.stock_low_filter, state.lowCount),
        ),
        selectedIndex = Filters.indexOf(state.filter),
        onSelect = { onAction(StockAction.FilterChanged(Filters[it])) },
    )
    val rows = state.visibleRows
    if (rows.isNotEmpty()) {
        CardList(items = rows) { row ->
            StockRowItem(row = row, onClick = { onAction(StockAction.Open(row.itemId)) })
        }
    }
}

@Composable
private fun StockActions(onAction: (StockAction) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
        modifier = Modifier.padding(horizontal = Barakat.spacing.s4, vertical = Barakat.spacing.s2),
    ) {
        BarakatButton(
            text = stringResource(Res.string.stock_add),
            icon = vectorResource(DesignRes.drawable.ic_plus),
            style = BarakatButtonStyle.Secondary,
            onClick = { onAction(StockAction.Add) },
            modifier = Modifier.weight(1f),
        )
        BarakatButton(
            text = stringResource(Res.string.stock_receipt),
            onClick = { onAction(StockAction.Receipt) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun EmptyStock(onAdd: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Barakat.spacing.s6),
    ) {
        Text(
            text = stringResource(Res.string.stock_empty_title),
            style = Barakat.type.title,
            color = BarakatColors.Ink,
            textAlign = TextAlign.Center,
        )
        Hint(stringResource(Res.string.stock_empty_hint))
        BarakatButton(
            text = stringResource(Res.string.stock_add),
            icon = vectorResource(DesignRes.drawable.ic_plus),
            onClick = onAdd,
        )
    }
}

@Composable
private fun Hint(text: String) {
    Text(text = text, style = Barakat.type.body, color = BarakatColors.InkMuted)
}
