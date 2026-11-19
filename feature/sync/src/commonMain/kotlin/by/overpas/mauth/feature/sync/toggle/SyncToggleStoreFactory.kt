package by.overpas.mauth.feature.sync.toggle

import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Intent
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import com.arkivanov.mvikotlin.core.store.Store

internal fun interface SyncToggleStoreFactory {

    fun create(): Store<Intent, State, Label>
}
