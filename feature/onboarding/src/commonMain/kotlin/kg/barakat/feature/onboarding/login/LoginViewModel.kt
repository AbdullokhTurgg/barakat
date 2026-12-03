package kg.barakat.feature.onboarding.login

import androidx.lifecycle.ViewModel
import kg.barakat.core.auth.GoogleSignInResult
import kg.barakat.core.navigation.Navigator
import kg.barakat.core.navigation.OnboardingRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.koin.core.annotation.KoinViewModel

@KoinViewModel
internal class LoginViewModel(private val navigator: Navigator) : ViewModel() {

    private val mutableState = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = mutableState.asStateFlow()

    fun onAction(action: LoginAction) {
        when (action) {
            LoginAction.GoogleStarted -> mutableState.update { LoginUiState(isSigningIn = true) }
            is LoginAction.GoogleFinished -> onGoogleFinished(action.result)
            LoginAction.WorkerCode -> navigator.navigate(OnboardingRoute.WorkerLogin)
        }
    }

    private fun onGoogleFinished(result: GoogleSignInResult) {
        mutableState.value = when (result) {
            GoogleSignInResult.Success -> LoginUiState().also {
                navigator.resetTo(OnboardingRoute.BusinessName)
            }
            GoogleSignInResult.Cancelled -> LoginUiState()
            is GoogleSignInResult.Failure -> LoginUiState(
                error = if (result.isNetwork) LoginError.Network else LoginError.Generic,
            )
        }
    }
}
