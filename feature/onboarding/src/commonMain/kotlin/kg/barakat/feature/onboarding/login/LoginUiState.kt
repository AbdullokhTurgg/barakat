package kg.barakat.feature.onboarding.login

import androidx.compose.runtime.Immutable
import kg.barakat.core.auth.GoogleSignInResult

@Immutable
internal data class LoginUiState(
    val isSigningIn: Boolean = false,
    val error: LoginError? = null,
)

internal enum class LoginError { Network, Generic }

internal sealed interface LoginAction {
    data object GoogleStarted : LoginAction
    data class GoogleFinished(val result: GoogleSignInResult) : LoginAction
    data object WorkerCode : LoginAction
}
