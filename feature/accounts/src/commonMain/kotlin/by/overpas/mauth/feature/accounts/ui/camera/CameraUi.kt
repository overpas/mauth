package by.overpas.mauth.feature.accounts.ui.camera

import androidx.compose.runtime.Composable
import by.overpas.mauth.core.camera.access.CameraAccessSheet
import by.overpas.mauth.core.camera.access.CameraAccessSheetTags
import by.overpas.mauth.core.camera.access.CameraAccessSheets
import by.overpas.mauth.feature.accounts.ui.AccountsTags

@Composable
internal fun CameraUi(
    sheet: CameraAccessSheet?,
    onDismiss: () -> Unit,
    onUseCameraClick: () -> Unit,
    onEnterManuallyClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
) {
    CameraAccessSheets(
        sheet = sheet,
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
        onDismiss = onDismiss,
        onUseCameraClick = onUseCameraClick,
        onEnterManuallyClick = onEnterManuallyClick,
        onOpenSettingsClick = onOpenSettingsClick,
    )
}
