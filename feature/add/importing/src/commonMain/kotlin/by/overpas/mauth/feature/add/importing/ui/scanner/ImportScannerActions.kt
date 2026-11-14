package by.overpas.mauth.feature.add.importing.ui.scanner

import androidx.compose.runtime.Stable

@Stable
internal data class ImportScannerActions(
    val onCodeRead: (String) -> Unit,
    val onTorchClick: () -> Unit,
    val onTorchAvailabilityChange: (Boolean) -> Unit,
    val onCameraError: () -> Unit,
    val onCloseClick: () -> Unit,
)
