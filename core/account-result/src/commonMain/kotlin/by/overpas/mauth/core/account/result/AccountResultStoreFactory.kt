package by.overpas.mauth.core.account.result

import com.arkivanov.mvikotlin.core.store.Store

fun interface AccountResultStoreFactory {

    fun create(): Store<
        AccountResultStore.Intent,
        AccountResultStore.State,
        AccountResultStore.Label,
        >
}
