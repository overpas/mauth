package by.overpas.mauth.feature.accounts.more

import com.arkivanov.mvikotlin.core.store.Store

internal fun interface MoreMenuStoreFactory {

    fun create(
        autoInit: Boolean,
    ): Store<MoreMenuStore.Intent, MoreMenuStore.State, MoreMenuStore.Label>
}
