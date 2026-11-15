package by.overpas.mauth.feature.export.session

import by.overpas.mauth.feature.export.session.ExportSessionStore.Intent
import by.overpas.mauth.feature.export.session.ExportSessionStore.Label
import by.overpas.mauth.feature.export.session.ExportSessionStore.State
import com.arkivanov.mvikotlin.core.store.Store

fun interface ExportSessionStoreFactory {

    fun create(): Store<Intent, State, Label>
}
