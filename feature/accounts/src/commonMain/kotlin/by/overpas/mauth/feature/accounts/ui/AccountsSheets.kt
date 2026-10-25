package by.overpas.mauth.feature.accounts.ui

import androidx.compose.runtime.Composable
import by.overpas.mauth.core.camera.access.CameraAccessSheetTags
import by.overpas.mauth.core.camera.access.CameraAccessSheets
import by.overpas.mauth.feature.accounts.AccountsState

@Composable
internal fun AccountsSheets(
    state: AccountsState,
    onRemoveConfirm: () -> Unit,
    onRemoveCancel: () -> Unit,
    onCameraSheetDismiss: () -> Unit,
    onUseCameraClick: () -> Unit,
    onCameraOffManualClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
) {
    state.confirmationAccount?.let { account ->
        RemoveConfirmationSheet(
            account = account,
            onConfirm = onRemoveConfirm,
            onCancel = onRemoveCancel,
        )
    }
    CameraAccessSheets(
        sheet = state.cameraSheet,
        tags = CameraAccessSheetTags(
            rationaleTitle = AccountsTags.CAMERA_RATIONALE_TITLE,
            rationaleMessage = AccountsTags.CAMERA_RATIONALE_MESSAGE,
            rationaleNote = AccountsTags.CAMERA_RATIONALE_NOTE,
            rationaleDismissButton = AccountsTags.CAMERA_RATIONALE_DISMISS_BUTTON,
            rationaleConfirmButton = AccountsTags.CAMERA_RATIONALE_CONFIRM_BUTTON,
            offTitle = AccountsTags.CAMERA_OFF_TITLE,
            offMessage = AccountsTags.CAMERA_OFF_MESSAGE,
            offManualButton = AccountsTags.CAMERA_OFF_MANUAL_BUTTON,
            offSettingsButton = AccountsTags.CAMERA_OFF_SETTINGS_BUTTON,
        ),
        onDismiss = onCameraSheetDismiss,
        onUseCameraClick = onUseCameraClick,
        onEnterManuallyClick = onCameraOffManualClick,
        onOpenSettingsClick = onOpenSettingsClick,
    )
}
