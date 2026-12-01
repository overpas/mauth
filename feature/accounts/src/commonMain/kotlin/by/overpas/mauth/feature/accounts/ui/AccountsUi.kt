package by.overpas.mauth.feature.accounts.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.design.ui.CollapsingTitleScaffold
import by.overpas.mauth.core.design.ui.FlatbirdScreen
import by.overpas.mauth.core.design.ui.FloatingActionButtonDefaults
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.accounts_title
import by.overpas.mauth.feature.accounts.AccountsComponent
import by.overpas.mauth.feature.accounts.AccountsState
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
fun AccountsUi(
    component: AccountsComponent,
    emptyState: @Composable (modifier: Modifier) -> Unit,
    addMenu: @Composable (isVisible: Boolean, isExtended: Boolean, modifier: Modifier) -> Unit,
    status: @Composable (modifier: Modifier) -> Unit,
    sheets: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    val actions = remember(component) {
        AccountsActions(
            searchActions = AccountsSearchActions(
                onAccountClick = component::onAccountClick,
                onAccountLongClick = component::onAccountLongClick,
                onQueryChange = component::onQueryChange,
                onClear = component::onClear,
                onMenuDismiss = component::onDismiss,
                onNextCodeClick = component::onNextCodeClick,
                onEditClick = component::onEditClick,
                onRemoveClick = component::onRemoveClick,
            ),
            sheetsActions = AccountsSheetsActions(
                onRemoveConfirm = component::onRemoveConfirm,
                onRemoveCancel = component::onRemoveCancel,
            ),
            moreActions = AccountsMoreActions(
                onMoreClick = component::onMenuClick,
                onDismiss = component::onMenuDismiss,
                onExportClick = component::onExportClick,
                onSyncClick = component::onSyncClick,
                onAppLockSettingsClick = component::onAppLockSettingsClick,
            ),
        )
    }
    AccountsContent(
        state = state,
        actions = actions,
        slots = AccountsSlots(
            emptyState = emptyState,
            addMenu = addMenu,
            status = status,
            sheets = sheets,
        ),
        modifier = modifier,
    )
}

@Composable
private fun AccountsContent(
    state: AccountsState,
    actions: AccountsActions,
    slots: AccountsSlots,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val focusRequester = remember { FocusRequester() }
    val coroutineScope = rememberCoroutineScope()
    val isExtended by remember { derivedStateOf { scrollState.value == 0 } }
    Box(modifier = modifier.testTag(AccountsTags.ROOT_CONTAINER)) {
        FlatbirdScreen(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                CollapsingTitleScaffold(
                    title = stringResource(Res.string.accounts_title),
                    scrollState = scrollState,
                    barTag = AccountsTags.BAR,
                    action = {
                        AccountsBarActions(
                            isVisible = state.hasAccounts,
                            isMoreMenuOpen = state.isMoreMenuOpen,
                            isAppLockAvailable = state.isAppLockAvailable,
                            moreActions = actions.moreActions,
                            onSearchClick = {
                                coroutineScope.launch {
                                    scrollState.animateScrollTo(0)
                                    focusRequester.requestFocus()
                                }
                            },
                        )
                    },
                    titleAction = { isCollapsed ->
                        AccountsTitleAction(
                            hasAccounts = state.hasAccounts,
                            isMoreMenuOpen = state.isMoreMenuOpen,
                            isAppLockAvailable = state.isAppLockAvailable,
                            isCollapsed = isCollapsed,
                            moreActions = actions.moreActions,
                        )
                    },
                ) {
                    if (state.isLoaded && !state.hasAccounts) {
                        slots.emptyState(Modifier.fillMaxWidth())
                    } else if (state.isLoaded) {
                        AccountsSearch(
                            state = state,
                            focusRequester = focusRequester,
                            actions = actions.searchActions,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Spacer(
                        modifier = Modifier.height(FloatingActionButtonDefaults.contentClearance),
                    )
                    Spacer(
                        modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars),
                    )
                }
                AccountsToasts(
                    notification = state.notification,
                    modifier = Modifier.align(Alignment.TopCenter),
                    status = slots.status,
                )
            }
        }
        slots.addMenu(!state.isSearching, isExtended, Modifier.fillMaxSize())
    }
    AccountsSheets(
        state = state,
        actions = actions.sheetsActions,
    )
    slots.sheets()
}
