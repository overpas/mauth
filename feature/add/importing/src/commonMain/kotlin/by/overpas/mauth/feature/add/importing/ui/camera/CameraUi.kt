package by.overpas.mauth.feature.add.importing.ui.camera

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import by.overpas.mauth.core.camera.access.CameraAccessComponent
import by.overpas.mauth.core.camera.access.CameraAccessSheetTags
import by.overpas.mauth.core.camera.access.CameraAccessUi
import by.overpas.mauth.feature.add.importing.ui.ImportTags

@Composable
fun ImportCameraAccessUi(
    component: CameraAccessComponent,
    modifier: Modifier = Modifier,
) {
    CameraAccessUi(
        component = component,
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
        modifier = modifier,
    )
}
