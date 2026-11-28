package by.overpas.mauth.feature.sync.ui.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.ui.FlatbirdSwitchRow
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.design.ui.ListGroup
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.sync_switch_label
import by.overpas.mauth.feature.sync.GoogleDriveSyncState
import by.overpas.mauth.feature.sync.ui.GoogleDriveSyncActions
import by.overpas.mauth.feature.sync.ui.GoogleDriveSyncTags
import by.overpas.mauth.feature.sync.ui.SyncAlertLine
import org.jetbrains.compose.resources.stringResource

private enum class CardRow {

    Switch,
    Details,
}

@Composable
internal fun CardContent(
    state: GoogleDriveSyncState,
    actions: GoogleDriveSyncActions,
    modifier: Modifier = Modifier,
) {
    val hasDetails = state.isOn || state.notice != null
    ListGroup(
        items = CardRow.entries.filter { row -> row == CardRow.Switch || hasDetails },
        itemKey = CardRow::name,
        modifier = modifier,
    ) { row ->
        when (row) {
            CardRow.Switch -> FlatbirdSwitchRow(
                title = stringResource(Res.string.sync_switch_label),
                isChecked = state.isOn,
                onCheckedChange = { actions.onSwitchClick() },
                switchTag = GoogleDriveSyncTags.SWITCH,
            )

            CardRow.Details -> CardDetails(
                state = state,
                onSignInAgainClick = actions.onSignInAgainClick,
            )
        }
    }
}

@Composable
private fun CardDetails(
    state: GoogleDriveSyncState,
    onSignInAgainClick: () -> Unit,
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
        if (state.notice != null) {
            SyncAlertLine(
                text = state.notice.text(),
                tag = GoogleDriveSyncTags.NOTICE,
            )
        }
        if (state.problem != null) {
            CardProblem(
                problem = state.problem,
                lastSync = state.lastSync,
                onSignInAgainClick = onSignInAgainClick,
            )
        } else if (state.notice == null) {
            CardStatus(lastSync = state.lastSync)
        }
    }
}
