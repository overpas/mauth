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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.camera.rememberCameraAccessRequest
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.ui.CollapsingTitleScaffold
import by.overpas.mauth.core.design.ui.FlatbirdScreen
import by.overpas.mauth.core.design.ui.FloatingActionButtonDefaults
import by.overpas.mauth.core.design.ui.SearchField
import by.overpas.mauth.core.qrimage.PickedImage
import by.overpas.mauth.core.qrimage.rememberQrImagePicker
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.accounts_search_clear_description
import by.overpas.mauth.core.strings.accounts_search_field_placeholder
import by.overpas.mauth.core.strings.accounts_title
import by.overpas.mauth.feature.accounts.AccountsComponent
import by.overpas.mauth.feature.accounts.AccountsState
import by.overpas.mauth.feature.accounts.ui.camera.CameraUi
import by.overpas.mauth.feature.accounts.ui.image.ImageUi
import by.overpas.mauth.feature.accounts.ui.remove.RemoveUi
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
fun AccountsUi(
    component: AccountsComponent,
    modifier: Modifier = Modifier,
    rememberImagePicker: @Composable (onResult: (PickedImage?) -> Unit) -> () -> Unit = { onResult ->
        rememberQrImagePicker(onResult)
    },
) {
    val state by component.state.collectAsStateWithLifecycle()
    val requestCameraAccess = rememberCameraAccessRequest(onResult = component::onCameraAccessResult)
    LaunchedEffect(state.isCameraAccessRequested) {
        if (state.isCameraAccessRequested) {
            requestCameraAccess()
        }
    }
    val requestImage = rememberImagePicker(component::onImagePicked)
    DisposableEffect(component) {
        onDispose { component.onImagePicked(null) }
    }
    LaunchedEffect(state.isImagePickerRequested) {
        if (state.isImagePickerRequested) {
            requestImage()
            component.onImageLaunch()
        }
    }
    AccountsContent(
        state = state,
        onAccountClick = component::onAccountClick,
        onAccountLongClick = component::onAccountLongClick,
        onAddClick = component::onNewAccountClick,
        onAddMenuDismiss = component::onNewAccountMenuDismiss,
        onScanClick = component::onScanClick,
        onEnterManuallyClick = component::onEnterManuallyClick,
        onImportClick = component::onImportClick,
        onChooseImageClick = component::onChooseImageClick,
        onImageProblemDismiss = component::onImageProblemDismiss,
        onChooseAnotherImageClick = component::onChooseAnotherImageClick,
        onCameraAccessStepDismiss = component::onCameraAccessStepDismiss,
        onUseCameraClick = component::onUseCameraClick,
        onOpenSettingsClick = component::onOpenSettingsClick,
        onCameraOffManualClick = component::onCameraOffManualClick,
        onQueryChange = component::onQueryChange,
        onClear = component::onClear,
        onMenuDismiss = component::onDismiss,
        onNextCodeClick = component::onNextCodeClick,
        onEditClick = component::onEditClick,
        onRemoveClick = component::onRemoveClick,
        onRemoveConfirm = component::onRemoveConfirm,
        onRemoveCancel = component::onRemoveCancel,
        modifier = modifier,
    )
}

@Composable
private fun AccountsContent(
    state: AccountsState,
    onAccountClick: (String) -> Unit,
    onAccountLongClick: (String) -> Unit,
    onAddClick: () -> Unit,
    onAddMenuDismiss: () -> Unit,
    onScanClick: () -> Unit,
    onEnterManuallyClick: () -> Unit,
    onImportClick: () -> Unit,
    onChooseImageClick: () -> Unit,
    onImageProblemDismiss: () -> Unit,
    onChooseAnotherImageClick: () -> Unit,
    onCameraAccessStepDismiss: () -> Unit,
    onUseCameraClick: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onCameraOffManualClick: () -> Unit,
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
                            SearchBarAction(
                                onClick = {
                                    coroutineScope.launch {
                                        scrollState.animateScrollTo(0)
                                        focusRequester.requestFocus()
                                    }
                                },
                            )
                        }
                    } else {
                        null
                    },
                ) {
                    if (state.isLoaded && !state.hasAccounts) {
                        NoAccountsState(
                            isCameraAvailable = state.isCameraAvailable,
                            onImportClick = onImportClick,
                            modifier = Modifier.fillMaxWidth(),
                        )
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
                AccountsToast(
                    notification = state.notification,
                    isImageReadingShown = state.isImageReadingShown,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        }
        AddAccountMenu(
            isVisible = !state.isSearching,
            isOpen = state.isAddMenuOpen,
            isExtended = isExtended,
            isCameraAvailable = state.isCameraAvailable,
            onAddClick = onAddClick,
            onDismiss = onAddMenuDismiss,
            onScanClick = onScanClick,
            onEnterManuallyClick = onEnterManuallyClick,
            onImportClick = onImportClick,
            onChooseImageClick = onChooseImageClick,
            modifier = Modifier.fillMaxSize(),
        )
    }
    state.confirmationAccount?.let { account -> RemoveUi(account, onRemoveConfirm, onRemoveCancel) }
    state.imageProblem?.let { problem -> ImageUi(problem, onImageProblemDismiss, onChooseAnotherImageClick) }
    CameraUi(
        step = state.cameraAccessStep,
        onDismiss = onCameraAccessStepDismiss,
        onUseCameraClick = onUseCameraClick,
        onEnterManuallyClick = onCameraOffManualClick,
        onOpenSettingsClick = onOpenSettingsClick,
    )
}
