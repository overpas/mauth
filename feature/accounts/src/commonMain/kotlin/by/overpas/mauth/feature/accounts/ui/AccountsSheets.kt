package by.overpas.mauth.feature.accounts.ui

import androidx.compose.runtime.Composable
import by.overpas.mauth.feature.accounts.AccountsState
import by.overpas.mauth.feature.accounts.ui.camera.CameraUi
import by.overpas.mauth.feature.accounts.ui.image.ImageUi
import by.overpas.mauth.feature.accounts.ui.remove.RemoveUi

@Composable
internal fun AccountsSheets(
    state: AccountsState,
    actions: AccountsSheetsActions,
) {
    state.confirmationAccount?.let { account ->
        RemoveUi(
            account = account,
            onConfirm = actions.onRemoveConfirm,
            onCancel = actions.onRemoveCancel,
        )
    }
    state.imageProblem?.let { problem ->
        ImageUi(
            problem = problem,
            onDismiss = actions.onImageProblemDismiss,
            onChooseAnotherClick = actions.onChooseAnotherImageClick,
        )
    }
    CameraUi(
        step = state.cameraAccessStep,
        onDismiss = actions.onCameraAccessStepDismiss,
        onUseCameraClick = actions.onUseCameraClick,
        onEnterManuallyClick = actions.onCameraOffManualClick,
        onOpenSettingsClick = actions.onOpenSettingsClick,
    )
}
