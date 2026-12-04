package kg.barakat.feature.onboarding.worker

import androidx.compose.runtime.Immutable
import kg.barakat.core.auth.worker.InvitePreview
import kg.barakat.core.auth.worker.WorkerAuthError

internal const val CODE_LENGTH = 6
internal const val PIN_LENGTH = 4

@Immutable
internal data class WorkerLoginUiState(
    val code: String = "",
    val pin: String = "",
    val preview: InvitePreview? = null,
    val isBusy: Boolean = false,
    val error: WorkerAuthError? = null,
) {
    val canLogin: Boolean
        get() = preview != null && pin.length == PIN_LENGTH && !isBusy
}

internal sealed interface WorkerLoginAction {
    data class CodeChanged(val value: String) : WorkerLoginAction
    data class PinChanged(val value: String) : WorkerLoginAction
    data object Login : WorkerLoginAction
    data object Back : WorkerLoginAction
}
