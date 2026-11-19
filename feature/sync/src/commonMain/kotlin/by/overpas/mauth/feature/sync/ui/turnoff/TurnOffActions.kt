package by.overpas.mauth.feature.sync.ui.turnoff

import androidx.compose.runtime.Stable

@Stable
internal data class TurnOffActions(
    val onKeepClick: () -> Unit,
    val onDeleteClick: () -> Unit,
    val onDismiss: () -> Unit,
)
