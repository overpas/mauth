package by.overpas.mauth.core.lock.confirmation

import com.arkivanov.mvikotlin.core.store.Store

fun interface ConfirmationStoreFactory {

    fun create(
        autoInit: Boolean,
    ): Store<ConfirmationStore.Intent, ConfirmationStore.State, ConfirmationStore.Label>
}
