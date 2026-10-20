package by.overpas.mauth.feature.accounts

interface AccountsEntryNavigator {

    fun navigateToAddManually()

    fun onAccountAdded(accountId: String)
}
