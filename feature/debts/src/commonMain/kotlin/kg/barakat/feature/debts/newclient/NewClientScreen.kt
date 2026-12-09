package kg.barakat.feature.debts.newclient

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.BarakatButtonStyle
import kg.barakat.core.designsystem.component.TextFieldCard
import kg.barakat.core.designsystem.component.TopBar
import kg.barakat.core.designsystem.resources.ic_users
import kg.barakat.feature.debts.resources.Res
import kg.barakat.feature.debts.resources.new_client_contacts
import kg.barakat.feature.debts.resources.new_client_error
import kg.barakat.feature.debts.resources.new_client_hint
import kg.barakat.feature.debts.resources.new_client_name
import kg.barakat.feature.debts.resources.new_client_note
import kg.barakat.feature.debts.resources.new_client_phone
import kg.barakat.feature.debts.resources.new_client_save
import kg.barakat.feature.debts.resources.new_client_subtitle
import kg.barakat.feature.debts.resources.new_client_title
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import org.koin.compose.viewmodel.koinViewModel
import kg.barakat.core.designsystem.resources.Res as DesignRes

@Composable
internal fun NewClientRoute(viewModel: NewClientViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val contactPicker = rememberContactPicker {
        viewModel.onAction(NewClientAction.ContactPicked(it))
    }
    NewClientScreen(
        state = state,
        onPickContact = contactPicker::pick,
        onAction = viewModel::onAction,
    )
}

@Composable
internal fun NewClientScreen(
    state: NewClientUiState,
    onPickContact: () -> Unit,
    onAction: (NewClientAction) -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(BarakatColors.Surface)
            .imePadding(),
    ) {
        TopBar(
            title = stringResource(Res.string.new_client_title),
            subtitle = stringResource(Res.string.new_client_subtitle),
            onBack = { onAction(NewClientAction.Back) },
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Barakat.spacing.s4, vertical = Barakat.spacing.s2),
        ) {
            TextFieldCard(
                label = stringResource(Res.string.new_client_name),
                value = state.name,
                onValueChange = { onAction(NewClientAction.NameChanged(it)) },
            )
            TextFieldCard(
                label = stringResource(Res.string.new_client_phone),
                value = state.phone,
                keyboardType = KeyboardType.Phone,
                onValueChange = { onAction(NewClientAction.PhoneChanged(it)) },
            )
            TextFieldCard(
                label = stringResource(Res.string.new_client_note),
                value = state.note,
                imeAction = ImeAction.Done,
                onValueChange = { onAction(NewClientAction.NoteChanged(it)) },
            )
            BarakatButton(
                text = stringResource(Res.string.new_client_contacts),
                style = BarakatButtonStyle.Secondary,
                icon = vectorResource(DesignRes.drawable.ic_users),
                onClick = onPickContact,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(Res.string.new_client_hint),
                style = Barakat.type.label,
                color = BarakatColors.InkMuted,
            )
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3),
            modifier = Modifier
                .navigationBarsPadding()
                .padding(Barakat.spacing.s4),
        ) {
            if (state.hasError) {
                Text(
                    text = stringResource(Res.string.new_client_error),
                    style = Barakat.type.label,
                    color = BarakatColors.Danger500,
                )
            }
            BarakatButton(
                text = stringResource(Res.string.new_client_save),
                enabled = state.canSave,
                onClick = { onAction(NewClientAction.Save) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
