package kg.barakat.feature.onboarding.expenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.BarakatButtonStyle
import kg.barakat.core.designsystem.component.TextFieldCard
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.expense_amount
import kg.barakat.feature.onboarding.resources.item_cancel
import kg.barakat.feature.onboarding.resources.item_name
import kg.barakat.feature.onboarding.resources.item_save
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ExpenseDraftForm(
    draft: ExpenseDraft,
    canSave: Boolean,
    onChange: (ExpenseDraft) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3)) {
        TextFieldCard(
            label = stringResource(Res.string.item_name),
            value = draft.title,
            onValueChange = { onChange(draft.copy(title = it)) },
        )
        TextFieldCard(
            label = stringResource(Res.string.expense_amount),
            value = draft.amount,
            keyboardType = KeyboardType.Decimal,
            onValueChange = { onChange(draft.copy(amount = it)) },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s3)) {
            BarakatButton(
                text = stringResource(Res.string.item_cancel),
                style = BarakatButtonStyle.Ghost,
                onClick = onCancel,
                modifier = Modifier.weight(1f),
            )
            BarakatButton(
                text = stringResource(Res.string.item_save),
                style = BarakatButtonStyle.Secondary,
                enabled = canSave,
                onClick = onSave,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
