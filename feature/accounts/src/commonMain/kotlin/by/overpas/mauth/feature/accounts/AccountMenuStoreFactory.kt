package by.overpas.mauth.feature.accounts

import com.arkivanov.mvikotlin.core.store.Store

internal fun interface AccountMenuStoreFactory {

    fun create(autoInit: Boolean): Store<AccountMenuStore.Intent, AccountMenuStore.State, AccountMenuStore.Label>
}
