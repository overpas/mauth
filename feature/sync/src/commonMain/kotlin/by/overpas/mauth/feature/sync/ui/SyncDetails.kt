package by.overpas.mauth.feature.sync.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.feature.sync.GoogleDriveSyncState

@Composable
internal fun SyncDetails(
    state: GoogleDriveSyncState,
    actions: GoogleDriveSyncActions,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(Dimens.space4),
        verticalArrangement = Arrangement.spacedBy(Dimens.space2),
    ) {
        if (state.email != null) {
            FlatbirdText(
                text = state.email,
                modifier = Modifier.testTag(GoogleDriveSyncTags.EMAIL),
                tone = FlatbirdTone.Secondary,
            )
        }
        if (state.alert == null) {
            SyncStatusLine(lastSync = state.lastSync)
        } else {
            SyncProblem(alert = state.alert, state = state, actions = actions)
        }
    }
}
