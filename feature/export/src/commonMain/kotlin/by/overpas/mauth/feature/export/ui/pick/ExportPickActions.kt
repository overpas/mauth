package by.overpas.mauth.feature.export.ui.pick

import androidx.compose.runtime.Stable

@Stable
internal data class ExportPickActions(
    val onCloseClick: () -> Unit,
    val onTransferCodesClick: () -> Unit,
    val onSingleCodesClick: () -> Unit,
)
