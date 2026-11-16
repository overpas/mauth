package by.overpas.mauth.feature.accounts

import by.overpas.mauth.feature.accounts.list.AccountListStoreFactory
import by.overpas.mauth.feature.accounts.menu.AccountMenuStoreFactory
import by.overpas.mauth.feature.accounts.more.MoreMenuStoreFactory
import dev.zacsweers.metro.Inject

@Inject
internal data class AccountsStoreFactories(
    val list: AccountListStoreFactory,
    val menu: AccountMenuStoreFactory,
    val more: MoreMenuStoreFactory,
)
