package by.overpas.mauth.feature.accounts.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.ui.FloatingActionButtonDefaults
import by.overpas.mauth.core.design.ui.SearchField
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.accounts_search_clear_description
import by.overpas.mauth.core.strings.accounts_search_field_placeholder
import by.overpas.mauth.feature.accounts.AccountsState
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AccountsBody(
    state: AccountsState,
    focusRequester: FocusRequester,
    onAccountClick: (String) -> Unit,
    onAccountLongClick: (String) -> Unit,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onMenuDismiss: () -> Unit,
    onNextCodeClick: () -> Unit,
    onEditClick: () -> Unit,
    onRemoveClick: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (state.isLoaded && !state.hasAccounts) {
            NoAccountsState(modifier = Modifier.fillMaxWidth())
        } else if (state.isLoaded) {
            SearchField(
                value = state.searchQuery,
                onValueChange = onQueryChange,
                onClear = onClear,
                placeholder = stringResource(Res.string.accounts_search_field_placeholder),
                clearDescription = stringResource(Res.string.accounts_search_clear_description),
                fieldTag = AccountsTags.SEARCH_FIELD,
                clearTag = AccountsTags.SEARCH_CLEAR_BUTTON,
                focusRequester = focusRequester,
            )
            SearchHint(
                isSearching = state.isSearching,
                foundCount = state.items.size,
                modifier = Modifier.padding(top = Dimens.space3, bottom = Dimens.space4),
            )
            SearchResults(
                items = state.items,
                trimmedSearchQuery = state.trimmedSearchQuery,
                menuAccount = state.menuAccount,
                markedAccountId = state.markedAccountId,
                onAccountClick = onAccountClick,
                onAccountLongClick = onAccountLongClick,
                onClear = onClear,
                onMenuDismiss = onMenuDismiss,
                onNextCodeClick = onNextCodeClick,
                onEditClick = onEditClick,
                onRemoveClick = onRemoveClick,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(modifier = Modifier.height(FloatingActionButtonDefaults.contentClearance))
        Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}
