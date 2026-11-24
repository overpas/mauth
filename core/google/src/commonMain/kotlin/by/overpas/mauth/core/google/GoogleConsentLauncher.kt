package by.overpas.mauth.core.google

import androidx.compose.runtime.Composable

@Composable
expect fun rememberGoogleConsentLauncher(
    onResult: (Result<AccessToken>) -> Unit,
): (GoogleAccount?) -> Unit
