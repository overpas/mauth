package by.overpas.notes.feature.note.list

import com.arkivanov.mvikotlin.core.store.Store

internal fun interface NoteListStoreFactory {

    fun create(): Store<NoteListStore.Intent, NoteListStore.State, NoteListStore.Label>
}
