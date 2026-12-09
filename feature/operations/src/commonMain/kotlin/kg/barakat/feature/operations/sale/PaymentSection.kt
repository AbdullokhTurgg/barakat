package kg.barakat.feature.operations.sale

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.component.ChevronRight
import kg.barakat.core.designsystem.component.FieldCard
import kg.barakat.core.designsystem.component.IconBadge
import kg.barakat.core.designsystem.component.RowTone
import kg.barakat.core.designsystem.component.SegmentedControl
import kg.barakat.core.designsystem.component.TextFieldCard
import kg.barakat.core.designsystem.format.dayMonthText
import kg.barakat.core.designsystem.resources.ic_clock
import kg.barakat.core.designsystem.resources.ic_users
import kg.barakat.feature.operations.resources.Res
import kg.barakat.feature.operations.resources.sale_client
import kg.barakat.feature.operations.resources.sale_client_choose
import kg.barakat.feature.operations.resources.sale_due
import kg.barakat.feature.operations.resources.sale_paid_now
import kg.barakat.feature.operations.resources.sale_pay_credit
import kg.barakat.feature.operations.resources.sale_pay_paid
import kg.barakat.feature.operations.resources.sale_pay_partial
import kg.barakat.feature.operations.resources.sale_payment
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import kg.barakat.core.designsystem.resources.Res as DesignRes

private val PayModes = PayMode.entries

@Composable
internal fun PaymentSection(state: SaleUiState, onAction: (SaleAction) -> Unit) {
    Text(
        text = stringResource(Res.string.sale_payment),
        style = Barakat.type.label,
        color = BarakatColors.InkMuted,
    )
    SegmentedControl(
        options = persistentListOf(
            stringResource(Res.string.sale_pay_paid),
            stringResource(Res.string.sale_pay_credit),
            stringResource(Res.string.sale_pay_partial),
        ),
        selectedIndex = PayModes.indexOf(state.payMode),
        onSelect = { onAction(SaleAction.PayModeChanged(PayModes[it])) },
    )
    if (!state.isCredit) return
    FieldCard(
        label = stringResource(Res.string.sale_client),
        value = state.client?.name ?: stringResource(Res.string.sale_client_choose),
        leading = {
            IconBadge(icon = vectorResource(DesignRes.drawable.ic_users), tone = RowTone.Gold)
        },
        trailing = { ChevronRight() },
        onClick = { onAction(SaleAction.OpenClients) },
    )
    DueDateField(state, onAction)
    if (state.payMode == PayMode.Partial) {
        TextFieldCard(
            label = stringResource(Res.string.sale_paid_now),
            value = state.paidNow,
            keyboardType = KeyboardType.Decimal,
            onValueChange = { onAction(SaleAction.PaidNowChanged(it)) },
        )
    }
}

@Composable
private fun DueDateField(state: SaleUiState, onAction: (SaleAction) -> Unit) {
    val dueDate = state.dueDate ?: return
    var isPickerOpen by remember { mutableStateOf(false) }
    FieldCard(
        label = stringResource(Res.string.sale_due),
        value = dayMonthText(dueDate),
        leading = {
            IconBadge(
                icon = vectorResource(DesignRes.drawable.ic_clock),
                container = BarakatColors.Surface,
                content = BarakatColors.InkMuted,
            )
        },
        trailing = { ChevronRight() },
        onClick = { isPickerOpen = true },
    )
    if (isPickerOpen) {
        DueDateDialog(
            initial = dueDate,
            onPick = {
                onAction(SaleAction.DueDateChanged(it))
                isPickerOpen = false
            },
            onDismiss = { isPickerOpen = false },
        )
    }
}
