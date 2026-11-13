package by.overpas.notes.feature.note.detail

import com.arkivanov.mvikotlin.core.store.Store

internal fun interface NoteDetailStoreFactory {

    fun create(
        noteId: Long,
    ): Store<NoteDetailStore.Intent, NoteDetailStore.State, NoteDetailStore.Label>
}
