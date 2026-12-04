package kg.barakat.feature.onboarding.worker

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
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kg.barakat.core.auth.worker.WorkerAuthError
import kg.barakat.core.designsystem.Barakat
import kg.barakat.core.designsystem.BarakatColors
import kg.barakat.core.designsystem.BarakatTheme
import kg.barakat.core.designsystem.component.BarakatButton
import kg.barakat.core.designsystem.component.DigitCodeField
import kg.barakat.core.designsystem.component.TopBar
import kg.barakat.feature.onboarding.component.HintText
import kg.barakat.feature.onboarding.resources.Res
import kg.barakat.feature.onboarding.resources.login_error_network
import kg.barakat.feature.onboarding.resources.worker_error_attempts
import kg.barakat.feature.onboarding.resources.worker_error_code
import kg.barakat.feature.onboarding.resources.worker_error_locked
import kg.barakat.feature.onboarding.resources.worker_error_pin
import kg.barakat.feature.onboarding.resources.worker_hint
import kg.barakat.feature.onboarding.resources.worker_login
import kg.barakat.feature.onboarding.resources.worker_subtitle
import kg.barakat.feature.onboarding.resources.worker_title
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun WorkerLoginRoute(viewModel: WorkerLoginViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    WorkerLoginScreen(state = state, onAction = viewModel::onAction)
}

@Composable
internal fun WorkerLoginScreen(state: WorkerLoginUiState, onAction: (WorkerLoginAction) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(BarakatColors.Surface)
            .imePadding(),
    ) {
        TopBar(
            title = stringResource(Res.string.worker_title),
            subtitle = stringResource(Res.string.worker_subtitle),
            onBack = { onAction(WorkerLoginAction.Back) },
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(Barakat.spacing.s4),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Barakat.spacing.s4, vertical = Barakat.spacing.s2),
        ) {
            HintText(stringResource(Res.string.worker_hint))
            DigitCodeField(
                value = state.code,
                length = CODE_LENGTH,
                onValueChange = { onAction(WorkerLoginAction.CodeChanged(it)) },
            )
            state.preview?.let { preview ->
                InviterCard(preview)
                PinCard(
                    pin = state.pin,
                    isFirstLogin = preview.isFirstLogin,
                    onPinChange = { onAction(WorkerLoginAction.PinChanged(it)) },
                )
            }
            state.error?.let {
                Text(
                    text = stringResource(it.message),
                    style = Barakat.type.label,
                    color = BarakatColors.Danger500,
                )
            }
        }
        BarakatButton(
            text = stringResource(Res.string.worker_login),
            enabled = state.canLogin,
            onClick = { onAction(WorkerLoginAction.Login) },
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(Barakat.spacing.s4),
        )
    }
}

private val WorkerAuthError.message: StringResource
    get() = when (this) {
        WorkerAuthError.InvalidCode -> Res.string.worker_error_code
        WorkerAuthError.WrongPin -> Res.string.worker_error_pin
        WorkerAuthError.PinLocked -> Res.string.worker_error_locked
        WorkerAuthError.TooManyAttempts -> Res.string.worker_error_attempts
        WorkerAuthError.Network -> Res.string.login_error_network
    }

@Preview
@Composable
private fun WorkerLoginScreenPreview() = BarakatTheme {
    WorkerLoginScreen(state = WorkerLoginUiState(code = "4829"), onAction = {})
}
