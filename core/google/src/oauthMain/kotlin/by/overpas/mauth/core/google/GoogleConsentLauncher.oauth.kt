package by.overpas.mauth.core.google

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState

@Composable
actual fun rememberGoogleConsentLauncher(
    onResult: (Result<AccessToken>) -> Unit,
): (GoogleAccount?) -> Unit {
    val currentOnResult by rememberUpdatedState(onResult)
    return { currentOnResult(Result.failure(GoogleException.NoAccess())) }
}
