package by.overpas.mauth.feature.accounts.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.design.ic_key
import by.overpas.mauth.core.design.ic_plus
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.ui.BottomActionBar
import by.overpas.mauth.core.design.ui.EmptyState
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdScreen
import by.overpas.mauth.core.design.ui.FlatbirdToast
import by.overpas.mauth.core.design.ui.ListGroup
import by.overpas.mauth.core.design.ui.ScreenHeader
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.accounts_add_button_label
import by.overpas.mauth.core.strings.accounts_empty_description
import by.overpas.mauth.core.strings.accounts_empty_title
import by.overpas.mauth.core.strings.accounts_hint
import by.overpas.mauth.core.strings.accounts_title
import by.overpas.mauth.feature.accounts.AccountsComponent
import by.overpas.mauth.feature.accounts.AccountsState
import org.jetbrains.compose.resources.stringResource
import by.overpas.mauth.core.design.Res as DesignRes

@Composable
fun AccountsUi(
    component: AccountsComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    AccountsContent(
        state = state,
        actions = AccountsActions(
            onAccountClick = component::onAccountClick,
            onAccountLongClick = component::onAccountLongClick,
            onMenuDismiss = component::onMenuDismiss,
            onNextCodeClick = component::onNextCodeClick,
            onEditClick = component::onEditClick,
            onRemoveClick = component::onRemoveClick,
            onRemoveConfirm = component::onRemoveConfirm,
            onRemoveCancel = component::onRemoveCancel,
        ),
        onAddClick = component::onAddClick,
        modifier = modifier,
    )
}

@Composable
private fun AccountsContent(
    state: AccountsState,
    actions: AccountsActions,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FlatbirdScreen(modifier = modifier.testTag(AccountsTags.ROOT_CONTAINER)) {
        ScreenHeader(
            title = stringResource(Res.string.accounts_title),
            hint = if (state.items.isEmpty()) null else stringResource(Res.string.accounts_hint),
        )
        Box(modifier = Modifier.weight(1f)) {
            if (state.items.isEmpty()) {
                EmptyState(
                    title = stringResource(Res.string.accounts_empty_title),
                    description = stringResource(Res.string.accounts_empty_description),
                    icon = DesignRes.drawable.ic_key,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = Dimens.space4, end = Dimens.space4, bottom = Dimens.space6)
                        .testTag(AccountsTags.EMPTY_STATE),
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = Dimens.space4, end = Dimens.space4, bottom = Dimens.space4),
                ) {
                    ListGroup(
                        items = state.items,
                        itemKey = { item -> item.id },
                        modifier = Modifier.fillMaxWidth(),
                    ) { item ->
                        AccountRow(
                            item = item,
                            index = state.items.indexOf(item),
                            isMenuOpen = state.menuAccount?.id == item.id,
                            actions = actions,
                        )
                    }
                }
            }
            FlatbirdToast(
                text = state.toast?.let { toast -> toast.text() },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .testTag(AccountsTags.TOAST),
            )
        }
        BottomActionBar {
            FlatbirdButton(
                text = stringResource(Res.string.accounts_add_button_label),
                onClick = onAddClick,
                modifier = Modifier.testTag(AccountsTags.ADD_BUTTON),
                icon = DesignRes.drawable.ic_plus,
            )
        }
    }
    state.confirmationAccount?.let { account ->
        RemoveConfirmationSheet(
            account = account,
            onConfirm = actions.onRemoveConfirm,
            onCancel = actions.onRemoveCancel,
        )
    }
}
