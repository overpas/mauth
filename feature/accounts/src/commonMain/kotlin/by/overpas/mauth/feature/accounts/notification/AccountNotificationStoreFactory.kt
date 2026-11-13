package by.overpas.mauth.feature.accounts.notification

import com.arkivanov.mvikotlin.core.store.Store

internal fun interface AccountNotificationStoreFactory {

    fun create(
        autoInit: Boolean,
    ): Store<AccountNotificationStore.Intent, AccountNotificationStore.State, Nothing>
}
