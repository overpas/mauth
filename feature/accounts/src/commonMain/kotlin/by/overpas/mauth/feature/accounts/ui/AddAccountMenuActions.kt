package by.overpas.mauth.feature.accounts.ui

import androidx.compose.runtime.Stable

@Stable
internal data class AddAccountMenuActions(
    val onAddClick: () -> Unit,
    val onDismiss: () -> Unit,
    val onScanClick: () -> Unit,
    val onEnterManuallyClick: () -> Unit,
    val onImportClick: () -> Unit,
    val onChooseImageClick: () -> Unit,
)
