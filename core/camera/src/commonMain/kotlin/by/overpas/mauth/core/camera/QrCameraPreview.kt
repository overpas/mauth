package by.overpas.mauth.core.camera

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun QrCameraPreview(
    isTorchOn: Boolean,
    onCodeRead: (String) -> Unit,
    onTorchAvailabilityChange: (Boolean) -> Unit,
    onCameraError: () -> Unit,
    modifier: Modifier = Modifier,
)
