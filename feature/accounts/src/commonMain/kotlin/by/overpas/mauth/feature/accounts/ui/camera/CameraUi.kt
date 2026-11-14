package by.overpas.mauth.feature.accounts.ui.camera

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import by.overpas.mauth.core.camera.access.CameraAccessComponent
import by.overpas.mauth.core.camera.access.CameraAccessSheetTags
import by.overpas.mauth.core.camera.access.CameraAccessUi
import by.overpas.mauth.feature.accounts.ui.AccountsTags

@Composable
fun AccountsCameraAccessUi(
    component: CameraAccessComponent,
    modifier: Modifier = Modifier,
) {
    CameraAccessUi(
        component = component,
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
        modifier = modifier,
    )
}
