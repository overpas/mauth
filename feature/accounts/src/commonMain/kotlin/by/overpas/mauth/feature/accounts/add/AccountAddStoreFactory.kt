package by.overpas.mauth.feature.accounts.add

import com.arkivanov.mvikotlin.core.store.Store

internal fun interface AccountAddStoreFactory {

    fun create(
        autoInit: Boolean,
    ): Store<AccountAddStore.Intent, AccountAddStore.State, AccountAddStore.Label>
}
