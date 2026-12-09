package kg.barakat.feature.stock.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.component.SegmentedControl
import kg.barakat.core.designsystem.component.TopBar
import kg.barakat.core.model.ItemKind
import kg.barakat.core.ui.item.ItemDraftForm
import kg.barakat.feature.stock.resources.Res
import kg.barakat.feature.stock.resources.item_new_title
import kg.barakat.feature.stock.resources.item_save_error
import kg.barakat.feature.stock.resources.kind_goods
import kg.barakat.feature.stock.resources.kind_product
import kg.barakat.feature.stock.resources.kind_raw
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun ItemEditRoute(viewModel: ItemEditViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ItemEditScreen(state = state, onAction = viewModel::onAction)
}

@Composable
internal fun ItemEditScreen(state: ItemEditUiState, onAction: (ItemEditAction) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(BarakatColors.Surface)
            .imePadding(),
    ) {
        TopBar(
            title = stringResource(Res.string.item_new_title),
            onBack = { onAction(ItemEditAction.Back) },
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = Barakat.spacing.s4, vertical = Barakat.spacing.s2),
        ) {
            SegmentedControl(
                options = state.kinds.map { kindTitle(it) }.toImmutableList(),
                selectedIndex = state.kinds.indexOf(state.kind),
                onSelect = { onAction(ItemEditAction.KindChanged(state.kinds[it])) },
            )
            if (state.isProduct) {
                ProductForm(state = state, onAction = onAction)
            } else {
                ItemDraftForm(
                    draft = state.draft,
                    asksSalePrice = state.asksSalePrice,
                    canSave = state.canSave,
                    onChange = { onAction(ItemEditAction.DraftChanged(it)) },
                    onSave = { onAction(ItemEditAction.Save) },
                    onCancel = { onAction(ItemEditAction.Back) },
                )
            }
            if (state.hasError) {
                Text(
                    text = stringResource(Res.string.item_save_error),
                    style = Barakat.type.label,
                    color = BarakatColors.Danger500,
                )
            }
        }
    }
}

@Composable
private fun kindTitle(kind: ItemKind): String = stringResource(
    when (kind) {
        ItemKind.Raw -> Res.string.kind_raw
        ItemKind.Product -> Res.string.kind_product
        else -> Res.string.kind_goods
    },
)
