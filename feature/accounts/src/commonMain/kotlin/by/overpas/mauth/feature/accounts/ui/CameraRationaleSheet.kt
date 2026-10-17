package by.overpas.mauth.feature.accounts.ui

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
import by.overpas.mauth.core.strings.accounts_camera_rationale_confirm_label
import by.overpas.mauth.core.strings.accounts_camera_rationale_dismiss_label
import by.overpas.mauth.core.strings.accounts_camera_rationale_message
import by.overpas.mauth.core.strings.accounts_camera_rationale_note
import by.overpas.mauth.core.strings.accounts_camera_rationale_title
import org.jetbrains.compose.resources.stringResource
import by.overpas.mauth.core.design.Res as DesignRes

@Composable
internal fun CameraRationaleSheet(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FlatbirdSheet(
        title = stringResource(Res.string.accounts_camera_rationale_title),
        onDismissRequest = onDismiss,
        actions = {
            FlatbirdButton(
                text = stringResource(Res.string.accounts_camera_rationale_dismiss_label),
                onClick = onDismiss,
                modifier = Modifier.testTag(AccountsTags.CAMERA_RATIONALE_DISMISS_BUTTON),
                variant = FlatbirdButtonVariant.Secondary,
            )
            FlatbirdButton(
                text = stringResource(Res.string.accounts_camera_rationale_confirm_label),
                onClick = onConfirm,
                modifier = Modifier.testTag(AccountsTags.CAMERA_RATIONALE_CONFIRM_BUTTON),
            )
        },
        modifier = modifier,
        icon = DesignRes.drawable.ic_camera,
        titleTag = AccountsTags.CAMERA_RATIONALE_TITLE,
    ) {
        FlatbirdText(
            text = stringResource(Res.string.accounts_camera_rationale_message),
            modifier = Modifier.testTag(AccountsTags.CAMERA_RATIONALE_MESSAGE),
            tone = FlatbirdTone.Secondary,
        )
        FlatbirdText(
            text = stringResource(Res.string.accounts_camera_rationale_note),
            modifier = Modifier
                .padding(top = Dimens.space2)
                .testTag(AccountsTags.CAMERA_RATIONALE_NOTE),
            tone = FlatbirdTone.Secondary,
        )
    }
}
