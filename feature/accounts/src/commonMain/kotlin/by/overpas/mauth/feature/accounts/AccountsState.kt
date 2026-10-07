package by.overpas.mauth.feature.accounts

data class AccountsState(
    val items: List<AccountItem>,
    val menuAccount: AccountItem? = null,
    val confirmationAccount: AccountItem? = null,
    val toast: AccountsToast? = null,
)
