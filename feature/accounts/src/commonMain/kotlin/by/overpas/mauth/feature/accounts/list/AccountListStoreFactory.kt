package by.overpas.mauth.feature.accounts.list

import com.arkivanov.mvikotlin.core.store.Store

internal fun interface AccountListStoreFactory {

    fun create(
        autoInit: Boolean,
    ): Store<AccountListStore.Intent, AccountListStore.State, AccountListStore.Label>
}
