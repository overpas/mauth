package by.overpas.mauth.feature.accounts.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import by.overpas.mauth.core.design.ic_key
import by.overpas.mauth.core.design.ic_search
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.ui.Avatar
import by.overpas.mauth.core.design.ui.ConfirmationSheet
import by.overpas.mauth.core.design.ui.CountdownRing
import by.overpas.mauth.core.design.ui.EmptyState
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdButtonVariant
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.design.ui.ListGroup
import by.overpas.mauth.core.design.ui.SelectableRow
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.accounts_countdown_description
import by.overpas.mauth.core.strings.accounts_counter_meta
import by.overpas.mauth.core.strings.accounts_empty_description
import by.overpas.mauth.core.strings.accounts_empty_title
import by.overpas.mauth.core.strings.accounts_hint
import by.overpas.mauth.core.strings.accounts_no_match_clear_label
import by.overpas.mauth.core.strings.accounts_no_match_description
import by.overpas.mauth.core.strings.accounts_no_match_title
import by.overpas.mauth.core.strings.accounts_remove_sheet_cancel_label
import by.overpas.mauth.core.strings.accounts_remove_sheet_confirm_label
import by.overpas.mauth.core.strings.accounts_remove_sheet_message
import by.overpas.mauth.core.strings.accounts_remove_sheet_title
import by.overpas.mauth.core.strings.accounts_remove_sheet_warning
import by.overpas.mauth.core.strings.accounts_search_count
import by.overpas.mauth.core.strings.accounts_toast_account_added
import by.overpas.mauth.core.strings.accounts_toast_code_copied
import by.overpas.mauth.core.strings.accounts_toast_edit_coming_soon
import by.overpas.mauth.feature.accounts.list.AccountItem
import by.overpas.mauth.feature.accounts.notification.AccountsNotification
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import by.overpas.mauth.core.design.Res as DesignRes

@Composable
internal fun AccountsNotification.text(): String =
    when (this) {
        is AccountsNotification.AccountAdded -> stringResource(Res.string.accounts_toast_account_added)
        is AccountsNotification.CodeCopied -> stringResource(Res.string.accounts_toast_code_copied, title)
        AccountsNotification.EditComingSoon -> stringResource(Res.string.accounts_toast_edit_coming_soon)
    }

@Composable
internal fun NoAccountsState(modifier: Modifier = Modifier) {
    EmptyState(
        title = stringResource(Res.string.accounts_empty_title),
        description = stringResource(Res.string.accounts_empty_description),
        icon = DesignRes.drawable.ic_key,
        modifier = modifier.testTag(AccountsTags.EMPTY_STATE),
    )
}

@Composable
internal fun SearchHint(
    isSearching: Boolean,
    foundCount: Int,
    modifier: Modifier = Modifier,
) {
    FlatbirdText(
        text = if (isSearching) {
            pluralStringResource(Res.plurals.accounts_search_count, foundCount, foundCount)
        } else {
            stringResource(Res.string.accounts_hint)
        },
        modifier = modifier.testTag(if (isSearching) AccountsTags.SEARCH_COUNT else AccountsTags.HINT),
        style = FlatbirdTheme.typography.bodySmall,
        tone = FlatbirdTone.Secondary,
    )
}

@Composable
internal fun SearchResults(
    items: List<AccountItem>,
    trimmedSearchQuery: String,
    menuAccount: AccountItem?,
    markedAccountId: String?,
    onAccountClick: (String) -> Unit,
    onAccountLongClick: (String) -> Unit,
    onClear: () -> Unit,
    onMenuDismiss: () -> Unit,
    onNextCodeClick: () -> Unit,
    onEditClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) {
        NoMatchState(
            searchQuery = trimmedSearchQuery,
            onClear = onClear,
            modifier = modifier,
        )
    } else {
        AccountList(
            items = items,
            menuAccount = menuAccount,
            markedAccountId = markedAccountId,
            onAccountClick = onAccountClick,
            onAccountLongClick = onAccountLongClick,
            onMenuDismiss = onMenuDismiss,
            onNextCodeClick = onNextCodeClick,
            onEditClick = onEditClick,
            onRemoveClick = onRemoveClick,
            modifier = modifier,
        )
    }
}

@Composable
private fun NoMatchState(
    searchQuery: String,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    EmptyState(
        title = stringResource(Res.string.accounts_no_match_title, searchQuery),
        description = stringResource(Res.string.accounts_no_match_description),
        icon = DesignRes.drawable.ic_search,
        modifier = modifier.testTag(AccountsTags.NO_MATCH_STATE),
        titleMaxLines = 1,
        action = {
            FlatbirdButton(
                text = stringResource(Res.string.accounts_no_match_clear_label),
                onClick = onClear,
                modifier = Modifier.testTag(AccountsTags.NO_MATCH_CLEAR_BUTTON),
                variant = FlatbirdButtonVariant.Secondary,
            )
        },
    )
}

@Composable
private fun AccountList(
    items: List<AccountItem>,
    menuAccount: AccountItem?,
    markedAccountId: String?,
    onAccountClick: (String) -> Unit,
    onAccountLongClick: (String) -> Unit,
    onMenuDismiss: () -> Unit,
    onNextCodeClick: () -> Unit,
    onEditClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ListGroup(
        items = items,
        itemKey = { item -> item.id },
        modifier = modifier,
    ) { item ->
        AccountRow(
            item = item,
            index = items.indexOf(item),
            isMenuOpen = menuAccount?.id == item.id,
            isMarked = markedAccountId == item.id,
            onClick = { onAccountClick(item.id) },
            onLongClick = { onAccountLongClick(item.id) },
            onMenuDismiss = onMenuDismiss,
            onNextCodeClick = onNextCodeClick,
            onEditClick = onEditClick,
            onRemoveClick = onRemoveClick,
        )
    }
}

@Composable
private fun AccountRow(
    item: AccountItem,
    index: Int,
    isMenuOpen: Boolean,
    isMarked: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onMenuDismiss: () -> Unit,
    onNextCodeClick: () -> Unit,
    onEditClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    LaunchedEffect(isMarked) {
        if (isMarked) {
            bringIntoViewRequester.bringIntoView()
        }
    }
    Box(modifier = modifier.bringIntoViewRequester(bringIntoViewRequester)) {
        SelectableRow(
            isSelected = isMenuOpen || isMarked,
            onClick = onClick,
            onLongClick = onLongClick,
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
            onDismiss = onMenuDismiss,
            onNextCodeClick = onNextCodeClick,
            onEditClick = onEditClick,
            onRemoveClick = onRemoveClick,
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
