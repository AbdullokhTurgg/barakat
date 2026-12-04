package kg.barakat.feature.onboarding.worker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.unit.dp
import kg.barakat.core.auth.worker.InvitePreview
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatRadius
import kg.barakat.core.designsystem.component.BrandMark
import kg.barakat.core.designsystem.component.DigitCodeField
import kg.barakat.core.designsystem.component.cardShadow
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.worker_invited_by
import kg.barakat.feature.onboarding.resources.worker_pin_create
import kg.barakat.feature.onboarding.resources.worker_pin_enter
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun InviterCard(preview: InvitePreview, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(BarakatRadius.md)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Barakat.spacing.s4),
        modifier = modifier
            .fillMaxWidth()
            .background(BarakatColors.Card, shape)
            .border(2.dp, BarakatColors.Emerald500, shape)
            .padding(Barakat.spacing.s4),
    ) {
        BrandMark()
        Column {
            Text(
                text = stringResource(Res.string.worker_invited_by),
                style = Barakat.type.label,
                color = BarakatColors.InkMuted,
            )
            Text(
                text = listOfNotNull(preview.businessName, preview.ownerName).joinToString(" · "),
                style = Barakat.type.heading.copy(fontWeight = FontWeight.SemiBold),
                color = BarakatColors.Ink,
            )
        }
    }
}

@Composable
internal fun PinCard(
    pin: String,
    isFirstLogin: Boolean,
    onPinChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(BarakatRadius.md)
    Column(
        verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s4),
        modifier = modifier
            .fillMaxWidth()
            .cardShadow(shape)
            .background(BarakatColors.Card, shape)
            .padding(Barakat.spacing.s4),
    ) {
        Text(
            text = stringResource(
                if (isFirstLogin) Res.string.worker_pin_create else Res.string.worker_pin_enter,
            ),
            style = Barakat.type.label,
            color = BarakatColors.InkMuted,
        )
        DigitCodeField(value = pin, length = PIN_LENGTH, masked = true, onValueChange = onPinChange)
    }
}
