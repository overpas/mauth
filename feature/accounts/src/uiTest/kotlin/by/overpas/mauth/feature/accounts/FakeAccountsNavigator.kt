package by.overpas.mauth.feature.accounts

class FakeAccountsNavigator : AccountsNavigator {

    var isNavigateToAddManuallyCalled = false

    override fun navigateToAddManually() {
        isNavigateToAddManuallyCalled = true
    }
}
