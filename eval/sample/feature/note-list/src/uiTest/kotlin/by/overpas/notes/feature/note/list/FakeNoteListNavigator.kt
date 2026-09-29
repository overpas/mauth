package by.overpas.notes.feature.note.list

class FakeNoteListNavigator : NoteListNavigator {

    var openedNoteId: Long? = null

    var isNavigateToAddNoteCalled = false

    override fun navigateToNoteDetail(noteId: Long) {
        openedNoteId = noteId
    }

    override fun navigateToAddNote() {
        isNavigateToAddNoteCalled = true
    }
}
