package by.overpas.mauth.feature.accounts.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.ic_cloud_upload
import by.overpas.mauth.core.design.ic_external
import by.overpas.mauth.core.design.ic_lock
import by.overpas.mauth.core.design.ic_more
import by.overpas.mauth.core.design.ui.FlatbirdIconButton
import by.overpas.mauth.core.design.ui.FlatbirdMenu
import by.overpas.mauth.core.design.ui.FlatbirdMenuItem
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.accounts_more_app_lock_label
import by.overpas.mauth.core.strings.accounts_more_button_description
import by.overpas.mauth.core.strings.accounts_more_export_label
import by.overpas.mauth.core.strings.accounts_more_sync_label
import org.jetbrains.compose.resources.stringResource
import by.overpas.mauth.core.design.Res as DesignRes

@Composable
internal fun MoreAction(
    isMenuExpanded: Boolean,
    hasAccounts: Boolean,
    isAppLockAvailable: Boolean,
    actions: AccountsMoreActions,
    buttonTag: String,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        FlatbirdIconButton(
            icon = DesignRes.drawable.ic_more,
            contentDescription = stringResource(Res.string.accounts_more_button_description),
            onClick = actions.onMoreClick,
            modifier = Modifier.testTag(buttonTag),
        )
        FlatbirdMenu(
            isExpanded = isMenuExpanded,
            onDismissRequest = actions.onDismiss,
        ) {
            if (hasAccounts) {
                FlatbirdMenuItem(
                    text = stringResource(Res.string.accounts_more_export_label),
                    icon = DesignRes.drawable.ic_external,
                    onClick = actions.onExportClick,
                    modifier = Modifier.testTag(AccountsTags.MORE_MENU_EXPORT_ITEM),
                )
            }
            FlatbirdMenuItem(
                text = stringResource(Res.string.accounts_more_sync_label),
                icon = DesignRes.drawable.ic_cloud_upload,
                onClick = actions.onSyncClick,
                modifier = Modifier.testTag(AccountsTags.MORE_MENU_SYNC_ITEM),
            )
            if (isAppLockAvailable) {
                FlatbirdMenuItem(
                    text = stringResource(Res.string.accounts_more_app_lock_label),
                    icon = DesignRes.drawable.ic_lock,
                    onClick = actions.onAppLockSettingsClick,
                    modifier = Modifier.testTag(AccountsTags.MORE_MENU_APP_LOCK_ITEM),
                )
            }
        }
    }
}

@Composable
internal fun AccountsBarActions(
    isVisible: Boolean,
    isMoreMenuOpen: Boolean,
    isAppLockAvailable: Boolean,
    moreActions: AccountsMoreActions,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isVisible) {
        Row(modifier = modifier) {
            SearchBarAction(onClick = onSearchClick)
            MoreAction(
                isMenuExpanded = isMoreMenuOpen,
                hasAccounts = true,
                isAppLockAvailable = isAppLockAvailable,
                actions = moreActions,
                buttonTag = AccountsTags.BAR_MORE_BUTTON,
            )
        }
    }
}

@Composable
internal fun AccountsTitleAction(
    hasAccounts: Boolean,
    isMoreMenuOpen: Boolean,
    isAppLockAvailable: Boolean,
    isCollapsed: Boolean,
    moreActions: AccountsMoreActions,
    modifier: Modifier = Modifier,
) {
    MoreAction(
        isMenuExpanded = isMoreMenuOpen && !isCollapsed,
        hasAccounts = hasAccounts,
        isAppLockAvailable = isAppLockAvailable,
        actions = moreActions,
        buttonTag = AccountsTags.MORE_BUTTON,
        modifier = modifier,
    )
}
