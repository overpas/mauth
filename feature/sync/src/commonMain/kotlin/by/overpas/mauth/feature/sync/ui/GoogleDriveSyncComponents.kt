package by.overpas.mauth.feature.sync.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import by.overpas.mauth.core.design.ui.FlatbirdSwitchRow
import by.overpas.mauth.core.design.ui.ListGroup
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.sync_switch_label
import by.overpas.mauth.feature.sync.GoogleDriveSyncState
import org.jetbrains.compose.resources.stringResource

private enum class SyncCardRow {

    Switch,
    Details,
}

@Composable
internal fun SyncCard(
    state: GoogleDriveSyncState,
    actions: GoogleDriveSyncActions,
    modifier: Modifier = Modifier,
) {
    val hasDetails = state.isOn || state.alert != null
    ListGroup(
        items = SyncCardRow.entries.filter { row -> row == SyncCardRow.Switch || hasDetails },
        itemKey = SyncCardRow::name,
        modifier = modifier,
    ) { row ->
        when (row) {
            SyncCardRow.Switch -> FlatbirdSwitchRow(
                title = stringResource(Res.string.sync_switch_label),
                isChecked = state.isOn,
                onCheckedChange = { actions.onSwitchClick() },
                switchTag = GoogleDriveSyncTags.SWITCH,
            )

            SyncCardRow.Details -> SyncDetails(state = state, actions = actions)
        }
    }
}
