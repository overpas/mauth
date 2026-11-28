package by.overpas.mauth.feature.accounts.image

import com.arkivanov.mvikotlin.core.store.Store

fun interface AccountImageStoreFactory {

    fun create(
        autoInit: Boolean,
    ): Store<AccountImageStore.Intent, AccountImageStore.State, AccountImageStore.Label>
}
