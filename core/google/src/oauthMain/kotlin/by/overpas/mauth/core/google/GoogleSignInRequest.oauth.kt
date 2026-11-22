package by.overpas.mauth.core.google

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState

@Composable
actual fun rememberGoogleSignInRequest(onResult: (Result<String>) -> Unit): (String?) -> Unit {
    val currentOnResult by rememberUpdatedState(onResult)
    return { currentOnResult(Result.failure(GoogleException.NoAccess())) }
}
