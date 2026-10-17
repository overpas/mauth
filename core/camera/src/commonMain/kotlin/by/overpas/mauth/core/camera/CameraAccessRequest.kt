package by.overpas.mauth.core.camera

import androidx.compose.runtime.Composable

@Composable
expect fun rememberCameraAccessRequest(onResult: (Boolean) -> Unit): () -> Unit
