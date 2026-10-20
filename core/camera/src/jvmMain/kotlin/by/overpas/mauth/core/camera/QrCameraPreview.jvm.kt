package by.overpas.mauth.core.camera

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier

@Composable
actual fun QrCameraPreview(
    isTorchOn: Boolean,
    onCodeRead: (String) -> Unit,
    onTorchAvailabilityChange: (Boolean) -> Unit,
    onCameraError: () -> Unit,
    modifier: Modifier,
) {
    val currentOnCameraError by rememberUpdatedState(onCameraError)
    LaunchedEffect(Unit) {
        currentOnCameraError()
    }
}
