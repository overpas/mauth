package by.overpas.mauth.feature.add.importing.ui.pick

import androidx.compose.runtime.Stable

@Stable
internal data class ImportPickActions(
    val onCloseClick: () -> Unit,
    val onGoogleClick: () -> Unit,
    val onScanQrClick: () -> Unit,
    val onEnterManuallyClick: () -> Unit,
)
