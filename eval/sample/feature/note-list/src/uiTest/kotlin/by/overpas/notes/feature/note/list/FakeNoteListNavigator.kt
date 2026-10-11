package by.overpas.notes.feature.note.list

import kotlinx.coroutines.flow.MutableStateFlow

class FakeNoteListNavigator : NoteListNavigator {

    private val lastOpenedNoteId = MutableStateFlow<Long?>(null)

    private val navigatedToAddNote = MutableStateFlow(false)

    val openedNoteId: Long?
        get() = lastOpenedNoteId.value

    val isNavigateToAddNoteCalled: Boolean
        get() = navigatedToAddNote.value

    override fun navigateToNoteDetail(noteId: Long) {
        lastOpenedNoteId.value = noteId
    }

    override fun navigateToAddNote() {
        navigatedToAddNote.value = true
    }
}
