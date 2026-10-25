package by.overpas.mauth.feature.accounts.ui.remove

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.ui.ConfirmationSheet
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdButtonVariant
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.accounts_remove_sheet_cancel_label
import by.overpas.mauth.core.strings.accounts_remove_sheet_confirm_label
import by.overpas.mauth.core.strings.accounts_remove_sheet_message
import by.overpas.mauth.core.strings.accounts_remove_sheet_title
import by.overpas.mauth.core.strings.accounts_remove_sheet_warning
import by.overpas.mauth.feature.accounts.list.AccountItem
import by.overpas.mauth.feature.accounts.ui.AccountsTags
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun RemoveUi(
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
