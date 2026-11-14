package by.overpas.mauth.feature.accounts

import by.overpas.mauth.feature.accounts.list.AccountListStoreFactory
import by.overpas.mauth.feature.accounts.menu.AccountMenuStoreFactory
import dev.zacsweers.metro.Inject

@Inject
internal data class AccountsStoreFactories(
    val list: AccountListStoreFactory,
    val menu: AccountMenuStoreFactory,
)
