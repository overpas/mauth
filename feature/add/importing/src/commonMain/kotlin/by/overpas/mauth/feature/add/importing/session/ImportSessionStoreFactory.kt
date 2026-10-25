package by.overpas.mauth.feature.add.importing.session

import com.arkivanov.mvikotlin.core.store.Store

internal fun interface ImportSessionStoreFactory {

    fun create(): Store<ImportSessionStore.Intent, ImportSessionStore.State, ImportSessionStore.Label>
}
