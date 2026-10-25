package by.overpas.mauth.core.camera.access

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.ic_camera
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdButtonVariant
import by.overpas.mauth.core.design.ui.FlatbirdSheet
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.camera_access_off_manual_label
import by.overpas.mauth.core.strings.camera_access_off_message
import by.overpas.mauth.core.strings.camera_access_off_settings_label
import by.overpas.mauth.core.strings.camera_access_off_title
import by.overpas.mauth.core.strings.camera_access_rationale_confirm_label
import by.overpas.mauth.core.strings.camera_access_rationale_dismiss_label
import by.overpas.mauth.core.strings.camera_access_rationale_message
import by.overpas.mauth.core.strings.camera_access_rationale_note
import by.overpas.mauth.core.strings.camera_access_rationale_title
import org.jetbrains.compose.resources.stringResource
import by.overpas.mauth.core.design.Res as DesignRes

@Composable
fun CameraAccessSheets(
    sheet: CameraAccessSheet?,
    tags: CameraAccessSheetTags,
    onDismiss: () -> Unit,
    onUseCameraClick: () -> Unit,
    onEnterManuallyClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (sheet) {
        CameraAccessSheet.Rationale -> FlatbirdSheet(
            title = stringResource(Res.string.camera_access_rationale_title),
            onDismissRequest = onDismiss,
            modifier = modifier,
            actions = {
                FlatbirdButton(
                    text = stringResource(Res.string.camera_access_rationale_dismiss_label),
                    onClick = onDismiss,
                    modifier = Modifier.testTag(tags.rationaleDismissButton),
                    variant = FlatbirdButtonVariant.Secondary,
                )
                FlatbirdButton(
                    text = stringResource(Res.string.camera_access_rationale_confirm_label),
                    onClick = onUseCameraClick,
                    modifier = Modifier.testTag(tags.rationaleConfirmButton),
                )
            },
            icon = DesignRes.drawable.ic_camera,
            titleTag = tags.rationaleTitle,
        ) {
            FlatbirdText(
                text = stringResource(Res.string.camera_access_rationale_message),
                modifier = Modifier.testTag(tags.rationaleMessage),
                tone = FlatbirdTone.Secondary,
            )
            FlatbirdText(
                text = stringResource(Res.string.camera_access_rationale_note),
                modifier = Modifier
                    .padding(top = Dimens.space2)
                    .testTag(tags.rationaleNote),
                tone = FlatbirdTone.Secondary,
            )
        }

        CameraAccessSheet.Off -> FlatbirdSheet(
            title = stringResource(Res.string.camera_access_off_title),
            onDismissRequest = onDismiss,
            modifier = modifier,
            actions = {
                FlatbirdButton(
                    text = stringResource(Res.string.camera_access_off_manual_label),
                    onClick = onEnterManuallyClick,
                    modifier = Modifier.testTag(tags.offManualButton),
                    variant = FlatbirdButtonVariant.Secondary,
                )
                FlatbirdButton(
                    text = stringResource(Res.string.camera_access_off_settings_label),
                    onClick = onOpenSettingsClick,
                    modifier = Modifier.testTag(tags.offSettingsButton),
                )
            },
            icon = DesignRes.drawable.ic_camera,
            titleTag = tags.offTitle,
        ) {
            FlatbirdText(
                text = stringResource(Res.string.camera_access_off_message),
                modifier = Modifier.testTag(tags.offMessage),
                tone = FlatbirdTone.Secondary,
            )
        }

        null -> Unit
    }
}
