package by.overpas.mauth.feature.accounts.ui

import androidx.compose.runtime.Composable
import by.overpas.mauth.feature.accounts.AccountsState
import by.overpas.mauth.feature.accounts.ui.camera.CameraUi
import by.overpas.mauth.feature.accounts.ui.image.ImageUi
import by.overpas.mauth.feature.accounts.ui.remove.RemoveUi

@Composable
internal fun AccountsSheets(
    state: AccountsState,
    onRemoveConfirm: () -> Unit,
    onRemoveCancel: () -> Unit,
    onImageProblemDismiss: () -> Unit,
    onChooseAnotherImageClick: () -> Unit,
    onCameraAccessStepDismiss: () -> Unit,
    onUseCameraClick: () -> Unit,
    onCameraOffManualClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
) {
    state.confirmationAccount?.let { account ->
        RemoveUi(account = account, onConfirm = onRemoveConfirm, onCancel = onRemoveCancel)
    }
    state.imageProblem?.let { problem ->
        ImageUi(
            problem = problem,
            onDismiss = onImageProblemDismiss,
            onChooseAnotherClick = onChooseAnotherImageClick,
        )
    }
    CameraUi(
        step = state.cameraAccessStep,
        onDismiss = onCameraAccessStepDismiss,
        onUseCameraClick = onUseCameraClick,
        onEnterManuallyClick = onCameraOffManualClick,
        onOpenSettingsClick = onOpenSettingsClick,
    )
}
