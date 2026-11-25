package by.overpas.mauth.core.google.signin

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.error.GoogleException

@Composable
actual fun rememberGoogleConsentLauncher(
    onResult: (Result<AccessToken>) -> Unit,
): suspend (GoogleAccount?) -> Unit {
    val currentOnResult by rememberUpdatedState(onResult)
    return { currentOnResult(Result.failure(GoogleException.NoAccess())) }
}
