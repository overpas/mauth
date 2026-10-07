package by.overpas.mauth.feature.accounts

import com.arkivanov.mvikotlin.core.store.Store

internal fun interface AccountsStoreFactory {

    fun create(autoInit: Boolean): Store<AccountsStore.Intent, AccountsStore.State, AccountsStore.Label>
}
