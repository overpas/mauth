package by.overpas.mauth.feature.accounts.ui

import androidx.compose.runtime.Stable

@Stable
internal data class AccountsSheetsActions(
    val onRemoveConfirm: () -> Unit,
    val onRemoveCancel: () -> Unit,
    val onImageProblemDismiss: () -> Unit,
    val onChooseAnotherImageClick: () -> Unit,
    val onCameraAccessStepDismiss: () -> Unit,
    val onUseCameraClick: () -> Unit,
    val onCameraOffManualClick: () -> Unit,
    val onOpenSettingsClick: () -> Unit,
)
