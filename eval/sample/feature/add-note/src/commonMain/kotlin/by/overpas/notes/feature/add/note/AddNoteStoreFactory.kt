package by.overpas.notes.feature.add.note

import com.arkivanov.mvikotlin.core.store.Store

internal fun interface AddNoteStoreFactory {

    fun create(): Store<AddNoteStore.Intent, AddNoteStore.State, AddNoteStore.Label>
}
