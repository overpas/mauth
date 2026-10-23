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
import by.overpas.mauth.core.design.ic_camera
import by.overpas.mauth.core.design.ic_edit
import by.overpas.mauth.core.design.ic_key
import by.overpas.mauth.core.design.ic_qr_code
import by.overpas.mauth.core.design.ic_refresh
import by.overpas.mauth.core.design.ic_search
import by.overpas.mauth.core.design.ic_trash
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.ui.Avatar
import by.overpas.mauth.core.design.ui.ConfirmationSheet
import by.overpas.mauth.core.design.ui.CountdownRing
import by.overpas.mauth.core.design.ui.EmptyState
import by.overpas.mauth.core.design.ui.FabMenu
import by.overpas.mauth.core.design.ui.FabMenuItem
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdButtonVariant
import by.overpas.mauth.core.design.ui.FlatbirdMenu
import by.overpas.mauth.core.design.ui.FlatbirdMenuDivider
import by.overpas.mauth.core.design.ui.FlatbirdMenuItem
import by.overpas.mauth.core.design.ui.FlatbirdSheet
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.design.ui.ListGroup
import by.overpas.mauth.core.design.ui.SelectableRow
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.accounts_add_button_label
import by.overpas.mauth.core.strings.accounts_add_menu_close_label
import by.overpas.mauth.core.strings.accounts_add_menu_manual_label
import by.overpas.mauth.core.strings.accounts_add_menu_scan_label
import by.overpas.mauth.core.strings.accounts_camera_off_manual_label
import by.overpas.mauth.core.strings.accounts_camera_off_message
import by.overpas.mauth.core.strings.accounts_camera_off_settings_label
import by.overpas.mauth.core.strings.accounts_camera_off_title
import by.overpas.mauth.core.strings.accounts_camera_rationale_confirm_label
import by.overpas.mauth.core.strings.accounts_camera_rationale_dismiss_label
import by.overpas.mauth.core.strings.accounts_camera_rationale_message
import by.overpas.mauth.core.strings.accounts_camera_rationale_note
import by.overpas.mauth.core.strings.accounts_camera_rationale_title
import by.overpas.mauth.core.strings.accounts_countdown_description
import by.overpas.mauth.core.strings.accounts_counter_meta
import by.overpas.mauth.core.strings.accounts_empty_description
import by.overpas.mauth.core.strings.accounts_empty_title
import by.overpas.mauth.core.strings.accounts_hint
import by.overpas.mauth.core.strings.accounts_menu_edit_label
import by.overpas.mauth.core.strings.accounts_menu_next_code_label
import by.overpas.mauth.core.strings.accounts_menu_remove_label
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
import by.overpas.mauth.feature.accounts.add.AddSheet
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
        content = {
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

@Composable
private fun AccountMenu(
    item: AccountItem,
    isExpanded: Boolean,
    onDismiss: () -> Unit,
    onNextCodeClick: () -> Unit,
    onEditClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FlatbirdMenu(
        isExpanded = isExpanded,
        onDismissRequest = onDismiss,
        modifier = modifier,
    ) {
        if (item.kind is AccountItem.Kind.Hotp) {
            FlatbirdMenuItem(
                text = stringResource(Res.string.accounts_menu_next_code_label),
                icon = DesignRes.drawable.ic_refresh,
                onClick = onNextCodeClick,
                modifier = Modifier.testTag(AccountsTags.MENU_NEXT_CODE_ITEM),
            )
        }
        FlatbirdMenuItem(
            text = stringResource(Res.string.accounts_menu_edit_label),
            icon = DesignRes.drawable.ic_edit,
            onClick = onEditClick,
            modifier = Modifier.testTag(AccountsTags.MENU_EDIT_ITEM),
        )
        FlatbirdMenuDivider()
        FlatbirdMenuItem(
            text = stringResource(Res.string.accounts_menu_remove_label),
            icon = DesignRes.drawable.ic_trash,
            onClick = onRemoveClick,
            modifier = Modifier.testTag(AccountsTags.MENU_REMOVE_ITEM),
            isDestructive = true,
        )
    }
}

@Composable
internal fun AddAccountMenu(
    isVisible: Boolean,
    isOpen: Boolean,
    isExtended: Boolean,
    onAddClick: () -> Unit,
    onDismiss: () -> Unit,
    onScanClick: () -> Unit,
    onEnterManuallyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (isVisible) {
        FabMenu(
            label = stringResource(Res.string.accounts_add_button_label),
            closeLabel = stringResource(Res.string.accounts_add_menu_close_label),
            isOpen = isOpen,
            isExtended = isExtended,
            items = listOf(
                FabMenuItem(
                    label = stringResource(Res.string.accounts_add_menu_manual_label),
                    icon = DesignRes.drawable.ic_key,
                    tag = AccountsTags.ADD_MENU_MANUAL_ITEM,
                    onSelect = onEnterManuallyClick,
                ),
                FabMenuItem(
                    label = stringResource(Res.string.accounts_add_menu_scan_label),
                    icon = DesignRes.drawable.ic_qr_code,
                    tag = AccountsTags.ADD_MENU_SCAN_ITEM,
                    onSelect = onScanClick,
                ),
            ),
            onOpenChange = { willOpen -> if (willOpen) onAddClick() else onDismiss() },
            buttonTag = AccountsTags.ADD_BUTTON,
            scrimTag = AccountsTags.ADD_MENU_SCRIM,
            modifier = modifier,
        )
    }
}

@Composable
internal fun AddSheetHost(
    sheet: AddSheet?,
    onDismiss: () -> Unit,
    onUseCameraClick: () -> Unit,
    onEnterManuallyClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
) {
    when (sheet) {
        AddSheet.CameraRationale -> FlatbirdSheet(
            title = stringResource(Res.string.accounts_camera_rationale_title),
            onDismissRequest = onDismiss,
            actions = {
                FlatbirdButton(
                    text = stringResource(Res.string.accounts_camera_rationale_dismiss_label),
                    onClick = onDismiss,
                    modifier = Modifier.testTag(AccountsTags.CAMERA_RATIONALE_DISMISS_BUTTON),
                    variant = FlatbirdButtonVariant.Secondary,
                )
                FlatbirdButton(
                    text = stringResource(Res.string.accounts_camera_rationale_confirm_label),
                    onClick = onUseCameraClick,
                    modifier = Modifier.testTag(AccountsTags.CAMERA_RATIONALE_CONFIRM_BUTTON),
                )
            },
            icon = DesignRes.drawable.ic_camera,
            titleTag = AccountsTags.CAMERA_RATIONALE_TITLE,
        ) {
            FlatbirdText(
                text = stringResource(Res.string.accounts_camera_rationale_message),
                modifier = Modifier.testTag(AccountsTags.CAMERA_RATIONALE_MESSAGE),
                tone = FlatbirdTone.Secondary,
            )
            FlatbirdText(
                text = stringResource(Res.string.accounts_camera_rationale_note),
                modifier = Modifier
                    .padding(top = Dimens.space2)
                    .testTag(AccountsTags.CAMERA_RATIONALE_NOTE),
                tone = FlatbirdTone.Secondary,
            )
        }

        AddSheet.CameraOff -> FlatbirdSheet(
            title = stringResource(Res.string.accounts_camera_off_title),
            onDismissRequest = onDismiss,
            actions = {
                FlatbirdButton(
                    text = stringResource(Res.string.accounts_camera_off_manual_label),
                    onClick = onEnterManuallyClick,
                    modifier = Modifier.testTag(AccountsTags.CAMERA_OFF_MANUAL_BUTTON),
                    variant = FlatbirdButtonVariant.Secondary,
                )
                FlatbirdButton(
                    text = stringResource(Res.string.accounts_camera_off_settings_label),
                    onClick = onOpenSettingsClick,
                    modifier = Modifier.testTag(AccountsTags.CAMERA_OFF_SETTINGS_BUTTON),
                )
            },
            icon = DesignRes.drawable.ic_camera,
            titleTag = AccountsTags.CAMERA_OFF_TITLE,
        ) {
            FlatbirdText(
                text = stringResource(Res.string.accounts_camera_off_message),
                modifier = Modifier.testTag(AccountsTags.CAMERA_OFF_MESSAGE),
                tone = FlatbirdTone.Secondary,
            )
        }

        null -> Unit
    }
}
