package kg.barakat.feature.onboarding.items

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.BarakatButtonStyle
import kg.barakat.core.designsystem.component.Chip
import kg.barakat.core.designsystem.component.TextFieldCard
import kg.barakat.core.model.MeasureUnit
import kg.barakat.core.model.PurchaseUnit
import kg.barakat.feature.onboarding.component.ChipFlow
import kg.barakat.feature.onboarding.component.HintText
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.item_buy_as
import kg.barakat.feature.onboarding.resources.item_cancel
import kg.barakat.feature.onboarding.resources.item_content
import kg.barakat.feature.onboarding.resources.item_custom_unit
import kg.barakat.feature.onboarding.resources.item_name
import kg.barakat.feature.onboarding.resources.item_on_hand
import kg.barakat.feature.onboarding.resources.item_price
import kg.barakat.feature.onboarding.resources.item_sale_price
import kg.barakat.feature.onboarding.resources.item_save
import kg.barakat.feature.onboarding.resources.unit_custom
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ItemDraftForm(
    draft: ItemDraft,
    asksSalePrice: Boolean,
    canSave: Boolean,
    onChange: (ItemDraft) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s3)) {
        TextFieldCard(
            label = stringResource(Res.string.item_name),
            value = draft.name,
            onValueChange = { onChange(draft.copy(name = it)) },
        )
        HintText(stringResource(Res.string.item_buy_as))
        PurchaseUnitChips(draft = draft, onChange = onChange)
        if (draft.preset == null) {
            TextFieldCard(
                label = stringResource(Res.string.item_custom_unit),
                value = draft.customUnit,
                onValueChange = { onChange(draft.copy(customUnit = it)) },
            )
        }
        NumberField(
            label = stringResource(Res.string.item_content),
            value = draft.content,
            onValueChange = { onChange(draft.copy(content = it)) },
        )
        MeasureUnitChips(selected = draft.contentUnit) { onChange(draft.copy(contentUnit = it)) }
        Row(horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s3)) {
            NumberField(
                label = stringResource(Res.string.item_price),
                value = draft.price,
                onValueChange = { onChange(draft.copy(price = it)) },
                modifier = Modifier.weight(1f),
            )
            NumberField(
                label = stringResource(Res.string.item_on_hand),
                value = draft.onHand,
                onValueChange = { onChange(draft.copy(onHand = it)) },
                modifier = Modifier.weight(1f),
            )
        }
        if (asksSalePrice) {
            NumberField(
                label = stringResource(
                    Res.string.item_sale_price,
                    stringResource(draft.contentUnit.saleUnit.title),
                ),
                value = draft.salePrice,
                onValueChange = { onChange(draft.copy(salePrice = it)) },
            )
        }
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

@Composable
private fun PurchaseUnitChips(draft: ItemDraft, onChange: (ItemDraft) -> Unit) {
    ChipFlow {
        PurchaseUnit.Preset.entries.forEach { preset ->
            Chip(
                text = stringResource(preset.title),
                selected = draft.preset == preset,
                onClick = { onChange(draft.copy(preset = preset)) },
            )
        }
        Chip(
            text = stringResource(Res.string.unit_custom),
            selected = draft.preset == null,
            onClick = { onChange(draft.copy(preset = null)) },
        )
    }
}

@Composable
private fun MeasureUnitChips(selected: MeasureUnit, onSelect: (MeasureUnit) -> Unit) {
    ChipFlow {
        MeasureUnit.entries.forEach { unit ->
            Chip(
                text = stringResource(unit.title),
                selected = unit == selected,
                onClick = { onSelect(unit) },
            )
        }
    }
}

@Composable
private fun NumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    TextFieldCard(
        label = label,
        value = value,
        keyboardType = KeyboardType.Decimal,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
    )
}

private val MeasureUnit.saleUnit: MeasureUnit
    get() = when (this) {
        MeasureUnit.Kilogram, MeasureUnit.Gram -> MeasureUnit.Kilogram
        MeasureUnit.Liter, MeasureUnit.Milliliter -> MeasureUnit.Liter
        MeasureUnit.Piece -> MeasureUnit.Piece
    }
