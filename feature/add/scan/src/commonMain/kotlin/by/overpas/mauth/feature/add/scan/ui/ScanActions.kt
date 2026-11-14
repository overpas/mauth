package by.overpas.mauth.feature.add.scan.ui

import androidx.compose.runtime.Stable

@Stable
internal data class ScanActions(
    val onCodeRead: (String) -> Unit,
    val onTorchClick: () -> Unit,
    val onTorchAvailabilityChange: (Boolean) -> Unit,
    val onCameraError: () -> Unit,
    val onEnterManuallyClick: () -> Unit,
    val onCloseClick: () -> Unit,
)
