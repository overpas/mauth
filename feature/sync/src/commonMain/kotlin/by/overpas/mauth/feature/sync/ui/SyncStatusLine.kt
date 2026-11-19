package by.overpas.mauth.feature.sync.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.sync_status_last_sync
import by.overpas.mauth.core.strings.sync_status_not_synced
import by.overpas.mauth.feature.sync.LastSync
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SyncStatusLine(
    lastSync: LastSync?,
    modifier: Modifier = Modifier,
) {
    FlatbirdText(
        text = if (lastSync == null) {
            stringResource(Res.string.sync_status_not_synced)
        } else {
            stringResource(Res.string.sync_status_last_sync, lastSync.text())
        },
        modifier = modifier.testTag(GoogleDriveSyncTags.STATUS),
        tone = FlatbirdTone.Secondary,
    )
}
