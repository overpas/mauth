package by.overpas.mauth.lock

import by.overpas.mauth.lock.RootLockStore.State
import com.arkivanov.mvikotlin.core.store.Store

internal fun interface RootLockStoreFactory {

    fun create(autoInit: Boolean): Store<Nothing, State, Nothing>
}
