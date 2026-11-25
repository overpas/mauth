package by.overpas.mauth.core.google.signin

import androidx.compose.runtime.Composable
import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.account.GoogleAccount

@Composable
expect fun rememberGoogleConsentLauncher(
    onResult: (Result<AccessToken>) -> Unit,
): suspend (GoogleAccount?) -> Unit
