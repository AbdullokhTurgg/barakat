package kg.barakat.feature.onboarding.pinlock

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatTheme
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.BarakatButtonStyle
import kg.barakat.core.designsystem.component.BrandMark
import kg.barakat.core.designsystem.component.DigitCodeField
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.pin_lock_forgot
import kg.barakat.feature.onboarding.resources.pin_lock_hint
import kg.barakat.feature.onboarding.resources.pin_lock_other_code
import kg.barakat.feature.onboarding.resources.worker_error_pin
import kg.barakat.feature.onboarding.resources.worker_pin_enter
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun PinLockRoute(viewModel: PinLockViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    PinLockScreen(
        state = state,
        onPinChange = viewModel::onPinChange,
        onOtherCode = viewModel::onOtherCode,
    )
}

@Composable
internal fun PinLockScreen(
    state: PinLockUiState,
    onPinChange: (String) -> Unit,
    onOtherCode: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s4),
        modifier = Modifier
            .fillMaxSize()
            .background(BarakatColors.Surface)
            .systemBarsPadding()
            .padding(horizontal = Barakat.spacing.s5),
    ) {
        Spacer(Modifier.height(80.dp))
        BrandMark(size = 72.dp)
        Text(
            text = stringResource(Res.string.worker_pin_enter),
            style = Barakat.type.title,
            color = BarakatColors.Ink,
        )
        Text(
            text = stringResource(Res.string.pin_lock_hint),
            style = Barakat.type.body,
            color = BarakatColors.InkMuted,
            textAlign = TextAlign.Center,
        )
        DigitCodeField(
            value = state.pin,
            length = 4,
            masked = true,
            onValueChange = onPinChange,
            modifier = Modifier.padding(vertical = Barakat.spacing.s4),
        )
        if (state.isWrong) {
            Text(
                text = stringResource(Res.string.worker_error_pin),
                style = Barakat.type.label,
                color = BarakatColors.Danger500,
            )
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = stringResource(Res.string.pin_lock_forgot),
            style = Barakat.type.label,
            color = BarakatColors.InkMuted,
            textAlign = TextAlign.Center,
        )
        BarakatButton(
            text = stringResource(Res.string.pin_lock_other_code),
            style = BarakatButtonStyle.Ghost,
            onClick = onOtherCode,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Barakat.spacing.s4),
        )
    }
}

@Preview
@Composable
private fun PinLockScreenPreview() = BarakatTheme {
    PinLockScreen(state = PinLockUiState(pin = "12"), onPinChange = {}, onOtherCode = {})
}
