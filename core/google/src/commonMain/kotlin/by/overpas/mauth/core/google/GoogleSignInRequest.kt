package by.overpas.mauth.core.google

import androidx.compose.runtime.Composable

@Composable
expect fun rememberGoogleSignInRequest(onResult: (Result<String>) -> Unit): (String?) -> Unit
