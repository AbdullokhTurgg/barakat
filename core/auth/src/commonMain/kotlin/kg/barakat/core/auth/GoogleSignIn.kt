package kg.barakat.core.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.compose.auth.composable.NativeSignInResult
import io.github.jan.supabase.compose.auth.composable.NativeSignInState
import io.github.jan.supabase.compose.auth.composable.rememberSignInWithGoogle
import io.github.jan.supabase.compose.auth.composeAuth
import org.koin.compose.koinInject

@Stable
class GoogleSignIn internal constructor(private val state: NativeSignInState) {
    fun start() = state.startFlow()
}

@Composable
fun rememberGoogleSignIn(
    onResult: (GoogleSignInResult) -> Unit,
    client: SupabaseClient = koinInject(),
): GoogleSignIn {
    val state = client.composeAuth.rememberSignInWithGoogle(
        onResult = { onResult(it.toGoogleSignInResult()) },
    )
    return remember(state) { GoogleSignIn(state) }
}

private fun NativeSignInResult.toGoogleSignInResult(): GoogleSignInResult = when (this) {
    is NativeSignInResult.Success -> GoogleSignInResult.Success
    NativeSignInResult.ClosedByUser -> GoogleSignInResult.Cancelled
    is NativeSignInResult.NetworkError -> GoogleSignInResult.Failure(isNetwork = true)
    is NativeSignInResult.Error -> GoogleSignInResult.Failure(isNetwork = false)
}
