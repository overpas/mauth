package by.overpas.mauth.feature.export.ui.warning

import androidx.compose.runtime.Stable

@Stable
internal data class ExportWarningActions(
    val onConfirmClick: () -> Unit,
    val onCancelClick: () -> Unit,
)
