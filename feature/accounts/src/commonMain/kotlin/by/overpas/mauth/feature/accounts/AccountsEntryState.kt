package by.overpas.mauth.feature.accounts

import by.overpas.mauth.feature.accounts.add.AddSheet

data class AccountsEntryState(
    val isMenuOpen: Boolean = false,
    val sheet: AddSheet? = null,
)
