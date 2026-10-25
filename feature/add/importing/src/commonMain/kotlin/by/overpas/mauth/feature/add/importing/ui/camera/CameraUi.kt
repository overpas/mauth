package by.overpas.mauth.feature.add.importing.ui.camera

import androidx.compose.runtime.Composable
import by.overpas.mauth.core.camera.access.CameraAccessSheet
import by.overpas.mauth.core.camera.access.CameraAccessSheetTags
import by.overpas.mauth.core.camera.access.CameraAccessSheets
import by.overpas.mauth.feature.add.importing.ui.ImportTags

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
            rationaleTitle = ImportTags.CAMERA_RATIONALE_TITLE,
            rationaleMessage = ImportTags.CAMERA_RATIONALE_MESSAGE,
            rationaleNote = ImportTags.CAMERA_RATIONALE_NOTE,
            rationaleDismissButton = ImportTags.CAMERA_RATIONALE_DISMISS_BUTTON,
            rationaleConfirmButton = ImportTags.CAMERA_RATIONALE_CONFIRM_BUTTON,
            offTitle = ImportTags.CAMERA_OFF_TITLE,
            offMessage = ImportTags.CAMERA_OFF_MESSAGE,
            offManualButton = ImportTags.CAMERA_OFF_MANUAL_BUTTON,
            offSettingsButton = ImportTags.CAMERA_OFF_SETTINGS_BUTTON,
        ),
        onDismiss = onDismiss,
        onUseCameraClick = onUseCameraClick,
        onEnterManuallyClick = onEnterManuallyClick,
        onOpenSettingsClick = onOpenSettingsClick,
    )
}
