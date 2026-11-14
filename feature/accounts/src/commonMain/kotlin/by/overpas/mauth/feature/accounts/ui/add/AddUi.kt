package by.overpas.mauth.feature.accounts.ui.add

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.feature.accounts.add.AccountsAddComponent
import by.overpas.mauth.feature.accounts.ui.AddAccountMenu
import by.overpas.mauth.feature.accounts.ui.AddAccountMenuActions
import by.overpas.mauth.feature.accounts.ui.NoAccountsState

@Composable
fun AccountsEmptyUi(
    component: AccountsAddComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    NoAccountsState(
        isCameraAvailable = state.isCameraAvailable,
        onImportClick = component::onImportClick,
        modifier = modifier,
    )
}

@Composable
fun AccountsAddMenuUi(
    component: AccountsAddComponent,
    isVisible: Boolean,
    isExtended: Boolean,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    val actions = remember(component) {
        AddAccountMenuActions(
            onAddClick = component::onNewAccountClick,
            onDismiss = component::onNewAccountMenuDismiss,
            onScanClick = component::onScanClick,
            onEnterManuallyClick = component::onEnterManuallyClick,
            onImportClick = component::onImportClick,
            onChooseImageClick = component::onChooseImageClick,
        )
    }
    AddAccountMenu(
        isVisible = isVisible,
        isOpen = state.isMenuOpen,
        isExtended = isExtended,
        isCameraAvailable = state.isCameraAvailable,
        actions = actions,
        modifier = modifier,
    )
}
