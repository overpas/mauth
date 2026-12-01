package by.overpas.mauth.feature.lock.unlock

import by.overpas.mauth.feature.lock.unlock.LockScreenStore.Intent
import by.overpas.mauth.feature.lock.unlock.LockScreenStore.State
import com.arkivanov.mvikotlin.core.store.Store

internal fun interface LockScreenStoreFactory {

    fun create(): Store<Intent, State, Nothing>
}
