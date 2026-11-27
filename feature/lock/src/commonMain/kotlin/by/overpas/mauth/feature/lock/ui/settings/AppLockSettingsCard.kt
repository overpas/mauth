package by.overpas.mauth.feature.lock.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.ui.AlertLine
import by.overpas.mauth.core.design.ui.FlatbirdSwitchRow
import by.overpas.mauth.core.design.ui.ListGroup
import by.overpas.mauth.core.design.ui.TextAction
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.lock_open_settings_button
import by.overpas.mauth.core.strings.lock_settings_no_screen_lock_notice
import by.overpas.mauth.core.strings.lock_settings_switch_label
import by.overpas.mauth.feature.lock.AppLockSettingsState
import by.overpas.mauth.feature.lock.ui.LockTags
import org.jetbrains.compose.resources.stringResource

private enum class CardRow {

    Switch,
    Notice,
}

@Composable
internal fun AppLockSettingsCard(
    state: AppLockSettingsState,
    actions: AppLockSettingsActions,
    modifier: Modifier = Modifier,
) {
    ListGroup(
        items = CardRow.entries.filter { row -> row == CardRow.Switch || !state.hasScreenLock },
        itemKey = CardRow::name,
        modifier = modifier,
    ) { row ->
        when (row) {
            CardRow.Switch -> FlatbirdSwitchRow(
                title = stringResource(Res.string.lock_settings_switch_label),
                isChecked = state.isEnabled,
                onCheckedChange = { actions.onSwitchClick() },
                switchTag = LockTags.SETTINGS_SWITCH,
                isEnabled = state.hasScreenLock,
            )

            CardRow.Notice -> CardNotice(onSetUpScreenLockClick = actions.onSetUpScreenLockClick)
        }
    }
}

@Composable
private fun CardNotice(
    onSetUpScreenLockClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(Dimens.space4),
        verticalArrangement = Arrangement.spacedBy(Dimens.space2),
    ) {
        AlertLine(
            text = stringResource(Res.string.lock_settings_no_screen_lock_notice),
            tag = LockTags.SETTINGS_NOTICE,
        )
        TextAction(
            text = stringResource(Res.string.lock_open_settings_button),
            onClick = onSetUpScreenLockClick,
            modifier = Modifier.testTag(LockTags.SETTINGS_OPEN_SETTINGS_BUTTON),
        )
    }
}
