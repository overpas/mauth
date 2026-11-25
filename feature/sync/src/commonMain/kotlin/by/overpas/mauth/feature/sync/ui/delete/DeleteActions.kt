package by.overpas.mauth.feature.sync.ui.delete

import androidx.compose.runtime.Stable

@Stable
internal data class DeleteActions(
    val onConfirmClick: () -> Unit,
    val onDismiss: () -> Unit,
)
