package by.overpas.mauth.feature.lock.ui.unlock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import by.overpas.mauth.core.design.ic_lock
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.ui.BottomActionBar
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdIcon
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.lock_open_settings_button
import by.overpas.mauth.core.strings.lock_screen_no_screen_lock_text
import by.overpas.mauth.core.strings.lock_screen_text
import by.overpas.mauth.core.strings.lock_screen_title
import by.overpas.mauth.core.strings.lock_screen_unlock_button
import by.overpas.mauth.feature.lock.ui.LockTags
import org.jetbrains.compose.resources.stringResource
import by.overpas.mauth.core.design.Res as DesignRes

@Composable
internal fun LockScreenMessage(
    hasScreenLock: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.space6),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.space2, Alignment.CenterVertically),
    ) {
        FlatbirdIcon(icon = DesignRes.drawable.ic_lock, size = Dimens.iconLarge)
        FlatbirdText(
            text = stringResource(Res.string.lock_screen_title),
            modifier = Modifier.testTag(LockTags.SCREEN_TITLE),
            style = FlatbirdTheme.typography.title3,
            textAlign = TextAlign.Center,
        )
        FlatbirdText(
            text = if (hasScreenLock) {
                stringResource(Res.string.lock_screen_text)
            } else {
                stringResource(Res.string.lock_screen_no_screen_lock_text)
            },
            modifier = Modifier.testTag(LockTags.SCREEN_TEXT),
            style = FlatbirdTheme.typography.bodySmall,
            tone = FlatbirdTone.Secondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun LockScreenActionBar(
    hasScreenLock: Boolean,
    actions: LockScreenActions,
    modifier: Modifier = Modifier,
) {
    BottomActionBar(modifier = modifier) {
        if (hasScreenLock) {
            FlatbirdButton(
                text = stringResource(Res.string.lock_screen_unlock_button),
                onClick = actions.onUnlockClick,
                modifier = Modifier.testTag(LockTags.SCREEN_UNLOCK_BUTTON),
            )
        } else {
            FlatbirdButton(
                text = stringResource(Res.string.lock_open_settings_button),
                onClick = actions.onOpenSettingsClick,
                modifier = Modifier.testTag(LockTags.SCREEN_OPEN_SETTINGS_BUTTON),
            )
        }
    }
}
