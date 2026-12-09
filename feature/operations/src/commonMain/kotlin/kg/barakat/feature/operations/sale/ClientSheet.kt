package kg.barakat.feature.operations.sale

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.BarakatButtonStyle
import kg.barakat.core.designsystem.component.CardList
import kg.barakat.core.designsystem.component.OperationRow
import kg.barakat.core.designsystem.component.RowTone
import kg.barakat.core.designsystem.component.SearchField
import kg.barakat.core.designsystem.resources.ic_plus
import kg.barakat.core.designsystem.resources.ic_users
import kg.barakat.feature.operations.resources.Res
import kg.barakat.feature.operations.resources.sale_client
import kg.barakat.feature.operations.resources.sale_client_new
import kg.barakat.feature.operations.resources.sale_clients_empty
import kg.barakat.feature.operations.resources.sale_clients_search
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import kg.barakat.core.designsystem.resources.Res as DesignRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ClientSheet(state: SaleUiState, onAction: (SaleAction) -> Unit) {
    ModalBottomSheet(
        onDismissRequest = { onAction(SaleAction.CloseClients) },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = BarakatColors.Surface,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = Barakat.spacing.s4, vertical = Barakat.spacing.s2),
        ) {
            Text(
                text = stringResource(Res.string.sale_client),
                style = Barakat.type.heading,
                color = BarakatColors.Ink,
            )
            if (state.clients.isEmpty()) {
                Text(
                    text = stringResource(Res.string.sale_clients_empty),
                    style = Barakat.type.body,
                    color = BarakatColors.InkMuted,
                )
            } else {
                SearchField(
                    query = state.clientQuery,
                    onQueryChange = { onAction(SaleAction.ClientQueryChanged(it)) },
                    placeholder = stringResource(Res.string.sale_clients_search),
                )
                val icon = vectorResource(DesignRes.drawable.ic_users)
                CardList(items = state.filteredClients) { client ->
                    OperationRow(
                        icon = icon,
                        tone = RowTone.Gold,
                        title = client.name,
                        subtitle = client.phone.orEmpty(),
                        onClick = { onAction(SaleAction.ClientSelected(client)) },
                    )
                }
            }
            BarakatButton(
                text = stringResource(Res.string.sale_client_new),
                style = BarakatButtonStyle.Secondary,
                icon = vectorResource(DesignRes.drawable.ic_plus),
                onClick = { onAction(SaleAction.NewClient) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
