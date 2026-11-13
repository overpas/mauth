package by.overpas.mauth.feature.add.importing.session

import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Intent
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Label
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.State
import com.arkivanov.mvikotlin.core.store.Store

internal fun interface ImportSessionStoreFactory {

    fun create(): Store<Intent, State, Label>
}
