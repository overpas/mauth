package by.overpas.mauth.feature.accounts.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.camera.rememberCameraAccessRequest
import by.overpas.mauth.core.design.ic_search
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.ui.CollapsingTitleScaffold
import by.overpas.mauth.core.design.ui.FlatbirdIconButton
import by.overpas.mauth.core.design.ui.FlatbirdScreen
import by.overpas.mauth.core.design.ui.FlatbirdToast
import by.overpas.mauth.core.design.ui.FloatingActionButtonDefaults
import by.overpas.mauth.core.design.ui.SearchField
import by.overpas.mauth.core.design.ui.blockPointerInput
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.accounts_bar_search_description
import by.overpas.mauth.core.strings.accounts_search_clear_description
import by.overpas.mauth.core.strings.accounts_search_field_placeholder
import by.overpas.mauth.core.strings.accounts_title
import by.overpas.mauth.feature.accounts.AccountsComponent
import by.overpas.mauth.feature.accounts.AccountsEntryState
import by.overpas.mauth.feature.accounts.AccountsState
import by.overpas.mauth.feature.add.scan.ui.ScanUi
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import by.overpas.mauth.core.design.Res as DesignRes

@Composable
fun AccountsUi(
    component: AccountsComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    val entryState by component.entry.state.collectAsStateWithLifecycle()
    val scanSlot by component.entry.scanSlot.subscribeAsState()
    val requestCameraAccess = rememberCameraAccessRequest(onResult = component.entry::onCameraAccessResult)
    val currentRequestCameraAccess by rememberUpdatedState(requestCameraAccess)
    LaunchedEffect(component) {
        component.entry.cameraAccessRequests.collect { currentRequestCameraAccess() }
    }
    Box(modifier = modifier) {
        AccountsContent(
            state = state,
            entryState = entryState,
            onAccountClick = component::onAccountClick,
            onAccountLongClick = component::onAccountLongClick,
            onAddClick = component.entry::onAddClick,
            onAddMenuDismiss = component.entry::onAddMenuDismiss,
            onScanClick = component.entry::onScanClick,
            onEnterManuallyClick = component.entry::onEnterManuallyClick,
            onCameraSheetDismiss = component.entry::onCameraSheetDismiss,
            onUseCameraClick = component.entry::onUseCameraClick,
            onOpenSettingsClick = component.entry::onOpenSettingsClick,
            onQueryChange = component::onQueryChange,
            onClear = component::onClear,
            onMenuDismiss = component::onDismiss,
            onNextCodeClick = component::onNextCodeClick,
            onEditClick = component::onEditClick,
            onRemoveClick = component::onRemoveClick,
            onRemoveConfirm = component::onRemoveConfirm,
            onRemoveCancel = component::onRemoveCancel,
            modifier = Modifier.fillMaxSize(),
        )
        scanSlot.child?.let { child ->
            ScanUi(
                component = child.instance,
                modifier = Modifier.fillMaxSize().blockPointerInput(),
            )
        }
    }
}

@Composable
private fun AccountsContent(
    state: AccountsState,
    entryState: AccountsEntryState,
    onAccountClick: (String) -> Unit,
    onAccountLongClick: (String) -> Unit,
    onAddClick: () -> Unit,
    onAddMenuDismiss: () -> Unit,
    onScanClick: () -> Unit,
    onEnterManuallyClick: () -> Unit,
    onCameraSheetDismiss: () -> Unit,
    onUseCameraClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onMenuDismiss: () -> Unit,
    onNextCodeClick: () -> Unit,
    onEditClick: () -> Unit,
    onRemoveClick: () -> Unit,
    onRemoveConfirm: () -> Unit,
    onRemoveCancel: () -> Unit,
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
                    action = if (state.hasAccounts) {
                        {
                            FlatbirdIconButton(
                                icon = DesignRes.drawable.ic_search,
                                contentDescription = stringResource(Res.string.accounts_bar_search_description),
                                onClick = {
                                    coroutineScope.launch {
                                        scrollState.animateScrollTo(0)
                                        focusRequester.requestFocus()
                                    }
                                },
                                modifier = Modifier.testTag(AccountsTags.BAR_SEARCH_BUTTON),
                            )
                        }
                    } else {
                        null
                    },
                ) {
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
                FlatbirdToast(
                    text = state.notification?.let { notification -> notification.text() },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .testTag(AccountsTags.TOAST),
                )
            }
        }
        AddAccountMenu(
            isVisible = !state.isSearching,
            isOpen = entryState.isMenuOpen,
            isExtended = isExtended,
            onAddClick = onAddClick,
            onDismiss = onAddMenuDismiss,
            onScanClick = onScanClick,
            onEnterManuallyClick = onEnterManuallyClick,
            modifier = Modifier.fillMaxSize(),
        )
    }
    state.confirmationAccount?.let { account ->
        RemoveConfirmationSheet(
            account = account,
            onConfirm = onRemoveConfirm,
            onCancel = onRemoveCancel,
        )
    }
    AddSheetHost(
        sheet = entryState.sheet,
        onDismiss = onCameraSheetDismiss,
        onUseCameraClick = onUseCameraClick,
        onEnterManuallyClick = onEnterManuallyClick,
        onOpenSettingsClick = onOpenSettingsClick,
    )
}
