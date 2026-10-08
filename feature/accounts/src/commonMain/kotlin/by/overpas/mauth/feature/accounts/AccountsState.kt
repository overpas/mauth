package by.overpas.mauth.feature.accounts

data class AccountsState(
    val items: List<AccountItem>,
    val isLoaded: Boolean = false,
    val menuAccount: AccountItem? = null,
    val confirmationAccount: AccountItem? = null,
    val notification: AccountsNotification? = null,
)
