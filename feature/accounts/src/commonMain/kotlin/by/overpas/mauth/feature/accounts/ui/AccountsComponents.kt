package by.overpas.mauth.feature.accounts.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import by.overpas.mauth.core.design.ic_edit
import by.overpas.mauth.core.design.ic_refresh
import by.overpas.mauth.core.design.ic_trash
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.ui.Avatar
import by.overpas.mauth.core.design.ui.ConfirmationSheet
import by.overpas.mauth.core.design.ui.CountdownRing
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdButtonVariant
import by.overpas.mauth.core.design.ui.FlatbirdMenu
import by.overpas.mauth.core.design.ui.FlatbirdMenuDivider
import by.overpas.mauth.core.design.ui.FlatbirdMenuItem
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.design.ui.SelectableRow
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.accounts_countdown_description
import by.overpas.mauth.core.strings.accounts_counter_meta
import by.overpas.mauth.core.strings.accounts_menu_edit_label
import by.overpas.mauth.core.strings.accounts_menu_next_code_label
import by.overpas.mauth.core.strings.accounts_menu_remove_label
import by.overpas.mauth.core.strings.accounts_remove_sheet_cancel_label
import by.overpas.mauth.core.strings.accounts_remove_sheet_confirm_label
import by.overpas.mauth.core.strings.accounts_remove_sheet_message
import by.overpas.mauth.core.strings.accounts_remove_sheet_title
import by.overpas.mauth.core.strings.accounts_remove_sheet_warning
import by.overpas.mauth.core.strings.accounts_toast_code_copied
import by.overpas.mauth.core.strings.accounts_toast_edit_coming_soon
import by.overpas.mauth.feature.accounts.AccountsComponent
import by.overpas.mauth.feature.accounts.list.AccountItem
import by.overpas.mauth.feature.accounts.notification.AccountsNotification
import org.jetbrains.compose.resources.stringResource
import by.overpas.mauth.core.design.Res as DesignRes

@Composable
internal fun AccountsNotification.text(): String =
    when (this) {
        is AccountsNotification.CodeCopied -> stringResource(Res.string.accounts_toast_code_copied, title)
        AccountsNotification.EditComingSoon -> stringResource(Res.string.accounts_toast_edit_coming_soon)
    }

@Composable
internal fun AccountRow(
    item: AccountItem,
    index: Int,
    isMenuOpen: Boolean,
    component: AccountsComponent,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        SelectableRow(
            isSelected = isMenuOpen,
            onClick = { component.onAccountClick(item.id) },
            onLongClick = { component.onAccountLongClick(item.id) },
            modifier = Modifier.testTag(AccountsTags.account(index)),
        ) {
            Avatar(initial = item.initial)
            AccountDetails(item = item, modifier = Modifier.weight(1f))
            val kind = item.kind
            if (kind is AccountItem.Kind.Totp) {
                CountdownRing(
                    secondsLeft = kind.secondsLeft,
                    periodSeconds = kind.periodSeconds,
                    contentDescription = stringResource(Res.string.accounts_countdown_description, kind.secondsLeft),
                    modifier = Modifier.align(Alignment.CenterVertically),
                )
            }
        }
        AccountMenu(
            item = item,
            isExpanded = isMenuOpen,
            component = component,
            modifier = Modifier.matchParentSize(),
        )
    }
}

@Composable
private fun AccountDetails(
    item: AccountItem,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        AccountTitleLine(item = item)
        item.subtitle?.let { subtitle ->
            FlatbirdText(
                text = subtitle,
                style = FlatbirdTheme.typography.bodySmall,
                tone = FlatbirdTone.Secondary,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        }
        FlatbirdText(
            text = item.groupedCode,
            modifier = Modifier.padding(top = Dimens.space1),
            style = FlatbirdTheme.typography.numeral,
        )
    }
}

@Composable
private fun AccountTitleLine(
    item: AccountItem,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Dimens.space2),
        verticalAlignment = Alignment.Bottom,
    ) {
        FlatbirdText(
            text = item.title,
            modifier = Modifier.weight(1f),
            style = FlatbirdTheme.typography.bodyStrong,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
        )
        val kind = item.kind
        if (kind is AccountItem.Kind.Hotp) {
            FlatbirdText(
                text = stringResource(Res.string.accounts_counter_meta, kind.counter),
                style = FlatbirdTheme.typography.bodySmall,
                tone = FlatbirdTone.Secondary,
            )
        }
    }
}

@Composable
private fun AccountMenu(
    item: AccountItem,
    isExpanded: Boolean,
    component: AccountsComponent,
    modifier: Modifier = Modifier,
) {
    FlatbirdMenu(
        isExpanded = isExpanded,
        onDismissRequest = component::onMenuDismiss,
        modifier = modifier,
    ) {
        if (item.kind is AccountItem.Kind.Hotp) {
            FlatbirdMenuItem(
                text = stringResource(Res.string.accounts_menu_next_code_label),
                icon = DesignRes.drawable.ic_refresh,
                onClick = component::onNextCodeClick,
                modifier = Modifier.testTag(AccountsTags.MENU_NEXT_CODE_ITEM),
            )
        }
        FlatbirdMenuItem(
            text = stringResource(Res.string.accounts_menu_edit_label),
            icon = DesignRes.drawable.ic_edit,
            onClick = component::onEditClick,
            modifier = Modifier.testTag(AccountsTags.MENU_EDIT_ITEM),
        )
        FlatbirdMenuDivider()
        FlatbirdMenuItem(
            text = stringResource(Res.string.accounts_menu_remove_label),
            icon = DesignRes.drawable.ic_trash,
            onClick = component::onRemoveClick,
            modifier = Modifier.testTag(AccountsTags.MENU_REMOVE_ITEM),
            isDestructive = true,
        )
    }
}

@Composable
internal fun RemoveConfirmationSheet(
    account: AccountItem,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ConfirmationSheet(
        title = stringResource(Res.string.accounts_remove_sheet_title, account.title),
        onDismissRequest = onCancel,
        actions = {
            FlatbirdButton(
                text = stringResource(Res.string.accounts_remove_sheet_cancel_label),
                onClick = onCancel,
                modifier = Modifier.testTag(AccountsTags.REMOVE_CANCEL_BUTTON),
                variant = FlatbirdButtonVariant.Secondary,
            )
            FlatbirdButton(
                text = stringResource(Res.string.accounts_remove_sheet_confirm_label),
                onClick = onConfirm,
                modifier = Modifier.testTag(AccountsTags.REMOVE_CONFIRM_BUTTON),
                variant = FlatbirdButtonVariant.Danger,
            )
        },
        modifier = modifier,
    ) {
        FlatbirdText(
            text = stringResource(
                Res.string.accounts_remove_sheet_message,
                account.name?.takeIf(String::isNotBlank) ?: account.title,
                account.title,
            ),
            tone = FlatbirdTone.Secondary,
        )
        FlatbirdText(
            text = stringResource(Res.string.accounts_remove_sheet_warning),
            modifier = Modifier.padding(top = Dimens.space2),
            tone = FlatbirdTone.Secondary,
        )
    }
}
