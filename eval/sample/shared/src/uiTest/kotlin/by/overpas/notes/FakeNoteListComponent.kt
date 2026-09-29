package by.overpas.notes

import by.overpas.notes.feature.note.list.NoteListComponent
import by.overpas.notes.feature.note.list.NoteListState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeNoteListComponent : NoteListComponent {

    override val state: StateFlow<NoteListState> = MutableStateFlow(NoteListState())

    override fun onNoteClick(noteId: Long) =
        Unit

    override fun onAddClick() =
        Unit
}
