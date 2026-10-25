package by.overpas.mauth.feature.accounts.ui.menu

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.ic_edit
import by.overpas.mauth.core.design.ic_refresh
import by.overpas.mauth.core.design.ic_trash
import by.overpas.mauth.core.design.ui.FlatbirdMenu
import by.overpas.mauth.core.design.ui.FlatbirdMenuDivider
import by.overpas.mauth.core.design.ui.FlatbirdMenuItem
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.accounts_menu_edit_label
import by.overpas.mauth.core.strings.accounts_menu_next_code_label
import by.overpas.mauth.core.strings.accounts_menu_remove_label
import by.overpas.mauth.feature.accounts.list.AccountItem
import by.overpas.mauth.feature.accounts.ui.AccountsTags
import org.jetbrains.compose.resources.stringResource
import by.overpas.mauth.core.design.Res as DesignRes

@Composable
internal fun MenuUi(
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
