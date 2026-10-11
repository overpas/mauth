package by.overpas.mauth.feature.accounts

import kotlinx.coroutines.flow.MutableStateFlow

class FakeAccountsNavigator : AccountsNavigator {

    private val navigatedToAddManually = MutableStateFlow(false)

    val isNavigateToAddManuallyCalled: Boolean
        get() = navigatedToAddManually.value

    override fun navigateToAddManually() {
        navigatedToAddManually.value = true
    }
}
