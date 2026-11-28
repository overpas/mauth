package by.overpas.mauth.feature.sync.settings

import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Intent
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Label
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import com.arkivanov.mvikotlin.core.store.Store

internal fun interface SyncSettingsStoreFactory {

    fun create(): Store<Intent, State, Label>
}
