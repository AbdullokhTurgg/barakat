package kg.barakat.core.auth

sealed interface GoogleSignInResult {
    data object Success : GoogleSignInResult
    data object Cancelled : GoogleSignInResult
    data class Failure(val isNetwork: Boolean) : GoogleSignInResult
}
