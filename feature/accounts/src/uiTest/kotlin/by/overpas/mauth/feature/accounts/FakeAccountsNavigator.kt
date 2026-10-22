package by.overpas.mauth.feature.accounts

import kotlinx.coroutines.flow.MutableStateFlow

class FakeAccountsNavigator : AccountsNavigator {

    private val navigatedToAddManually = MutableStateFlow(false)

    private val navigatedToScan = MutableStateFlow(false)

    val isNavigateToAddManuallyCalled: Boolean
        get() = navigatedToAddManually.value

    val isNavigateToScanCalled: Boolean
        get() = navigatedToScan.value

    override fun navigateToAddManually() {
        navigatedToAddManually.value = true
    }

    override fun navigateToScan() {
        navigatedToScan.value = true
    }
}
