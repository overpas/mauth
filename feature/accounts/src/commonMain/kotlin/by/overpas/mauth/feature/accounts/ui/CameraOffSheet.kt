package by.overpas.mauth.feature.accounts.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.ic_camera
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdButtonVariant
import by.overpas.mauth.core.design.ui.FlatbirdSheet
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.accounts_camera_off_manual_label
import by.overpas.mauth.core.strings.accounts_camera_off_message
import by.overpas.mauth.core.strings.accounts_camera_off_settings_label
import by.overpas.mauth.core.strings.accounts_camera_off_title
import org.jetbrains.compose.resources.stringResource
import by.overpas.mauth.core.design.Res as DesignRes

@Composable
internal fun CameraOffSheet(
    onDismiss: () -> Unit,
    onEnterManually: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FlatbirdSheet(
        title = stringResource(Res.string.accounts_camera_off_title),
        onDismissRequest = onDismiss,
        actions = {
            FlatbirdButton(
                text = stringResource(Res.string.accounts_camera_off_manual_label),
                onClick = onEnterManually,
                modifier = Modifier.testTag(AccountsTags.CAMERA_OFF_MANUAL_BUTTON),
                variant = FlatbirdButtonVariant.Secondary,
            )
            FlatbirdButton(
                text = stringResource(Res.string.accounts_camera_off_settings_label),
                onClick = onOpenSettings,
                modifier = Modifier.testTag(AccountsTags.CAMERA_OFF_SETTINGS_BUTTON),
            )
        },
        modifier = modifier,
        icon = DesignRes.drawable.ic_camera,
        titleTag = AccountsTags.CAMERA_OFF_TITLE,
    ) {
        FlatbirdText(
            text = stringResource(Res.string.accounts_camera_off_message),
            modifier = Modifier.testTag(AccountsTags.CAMERA_OFF_MESSAGE),
            tone = FlatbirdTone.Secondary,
        )
    }
}
