package by.overpas.mauth.feature.sync.ui.delete

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.ui.ConfirmationSheet
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdButtonVariant
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.sync_cancel_button
import by.overpas.mauth.core.strings.sync_delete_confirm_button
import by.overpas.mauth.core.strings.sync_delete_error
import by.overpas.mauth.core.strings.sync_delete_message
import by.overpas.mauth.core.strings.sync_delete_title
import by.overpas.mauth.feature.sync.ui.GoogleDriveSyncTags
import by.overpas.mauth.feature.sync.ui.SyncAlertLine
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DeleteContent(
    isDeleting: Boolean,
    isDeletionFailed: Boolean,
    actions: DeleteActions,
    modifier: Modifier = Modifier,
) {
    ConfirmationSheet(
        title = stringResource(Res.string.sync_delete_title),
        onDismissRequest = actions.onDismiss,
        actions = {
            FlatbirdButton(
                text = stringResource(Res.string.sync_cancel_button),
                onClick = actions.onDismiss,
                modifier = Modifier.testTag(GoogleDriveSyncTags.DELETE_CANCEL_BUTTON),
                variant = FlatbirdButtonVariant.Secondary,
            )
            FlatbirdButton(
                text = stringResource(Res.string.sync_delete_confirm_button),
                onClick = actions.onConfirmClick,
                modifier = Modifier.testTag(GoogleDriveSyncTags.DELETE_CONFIRM_BUTTON),
                variant = FlatbirdButtonVariant.Danger,
                enabled = !isDeleting,
            )
        },
        modifier = modifier,
        titleTag = GoogleDriveSyncTags.DELETE_TITLE,
    ) {
        FlatbirdText(
            text = stringResource(Res.string.sync_delete_message),
            modifier = Modifier.testTag(GoogleDriveSyncTags.DELETE_MESSAGE),
            tone = FlatbirdTone.Secondary,
        )
        if (isDeletionFailed) {
            SyncAlertLine(
                text = stringResource(Res.string.sync_delete_error),
                tag = GoogleDriveSyncTags.DELETE_ERROR,
            )
        }
    }
}
