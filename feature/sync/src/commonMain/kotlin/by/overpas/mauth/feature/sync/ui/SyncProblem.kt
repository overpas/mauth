package by.overpas.mauth.feature.sync.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.design.ui.TextAction
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.sync_sign_in_again_button
import by.overpas.mauth.core.strings.sync_status_last_good_sync
import by.overpas.mauth.feature.sync.GoogleDriveSyncState
import by.overpas.mauth.feature.sync.SyncAlert
import org.jetbrains.compose.resources.stringResource

private val LAST_GOOD_SYNC_ALERTS = setOf(SyncAlert.NoConnection, SyncAlert.Failed)

@Composable
internal fun SyncProblem(
    alert: SyncAlert,
    state: GoogleDriveSyncState,
    actions: GoogleDriveSyncActions,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Dimens.space2),
    ) {
        SyncAlertLine(
            text = alert.text(),
            tag = if (state.isOn) GoogleDriveSyncTags.ERROR else GoogleDriveSyncTags.NOTICE,
        )
        if (alert in LAST_GOOD_SYNC_ALERTS && state.lastSync != null) {
            FlatbirdText(
                text = stringResource(Res.string.sync_status_last_good_sync, state.lastSync.text()),
                modifier = Modifier.testTag(GoogleDriveSyncTags.LAST_GOOD_SYNC),
                tone = FlatbirdTone.Secondary,
            )
        }
        if (alert == SyncAlert.NoAccess) {
            TextAction(
                text = stringResource(Res.string.sync_sign_in_again_button),
                onClick = actions.onSignInAgainClick,
                modifier = Modifier.testTag(GoogleDriveSyncTags.SIGN_IN_AGAIN_BUTTON),
            )
        }
    }
}
