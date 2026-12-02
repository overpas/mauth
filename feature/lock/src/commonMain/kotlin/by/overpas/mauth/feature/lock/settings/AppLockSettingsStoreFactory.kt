package by.overpas.mauth.feature.lock.settings

import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Intent
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.Label
import by.overpas.mauth.feature.lock.settings.AppLockSettingsStore.State
import com.arkivanov.mvikotlin.core.store.Store

internal fun interface AppLockSettingsStoreFactory {

    fun create(): Store<Intent, State, Label>
}
