package by.overpas.mauth.core.qrimage

import androidx.compose.runtime.Composable

@Composable
expect fun rememberQrImagePicker(onResult: (PickedImage?) -> Unit): () -> Unit
