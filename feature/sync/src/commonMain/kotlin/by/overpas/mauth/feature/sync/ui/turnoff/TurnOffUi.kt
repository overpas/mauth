package by.overpas.mauth.feature.sync.ui.turnoff

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.ic_trash
import by.overpas.mauth.core.design.ui.ConfirmationSheet
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdButtonVariant
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.design.ui.TextAction
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.sync_cancel_button
import by.overpas.mauth.core.strings.sync_turn_off_delete_button
import by.overpas.mauth.core.strings.sync_turn_off_keep_button
import by.overpas.mauth.core.strings.sync_turn_off_message
import by.overpas.mauth.core.strings.sync_turn_off_title
import by.overpas.mauth.feature.sync.ui.GoogleDriveSyncTags
import org.jetbrains.compose.resources.stringResource
import by.overpas.mauth.core.design.Res as DesignRes

@Composable
internal fun TurnOffContent(
    actions: TurnOffActions,
    modifier: Modifier = Modifier,
) {
    ConfirmationSheet(
        title = stringResource(Res.string.sync_turn_off_title),
        onDismissRequest = actions.onDismiss,
        actions = {
            FlatbirdButton(
                text = stringResource(Res.string.sync_turn_off_keep_button),
                onClick = actions.onKeepClick,
                modifier = Modifier.testTag(GoogleDriveSyncTags.TURN_OFF_KEEP_BUTTON),
            )
            FlatbirdButton(
                text = stringResource(Res.string.sync_turn_off_delete_button),
                onClick = actions.onDeleteClick,
                modifier = Modifier.testTag(GoogleDriveSyncTags.TURN_OFF_DELETE_BUTTON),
                variant = FlatbirdButtonVariant.DangerOutline,
                icon = DesignRes.drawable.ic_trash,
            )
            TextAction(
                text = stringResource(Res.string.sync_cancel_button),
                onClick = actions.onDismiss,
                modifier = Modifier.testTag(GoogleDriveSyncTags.TURN_OFF_CANCEL_BUTTON),
            )
        },
        modifier = modifier,
        titleTag = GoogleDriveSyncTags.TURN_OFF_TITLE,
    ) {
        FlatbirdText(
            text = stringResource(Res.string.sync_turn_off_message),
            modifier = Modifier.testTag(GoogleDriveSyncTags.TURN_OFF_MESSAGE),
            tone = FlatbirdTone.Secondary,
        )
    }
}
