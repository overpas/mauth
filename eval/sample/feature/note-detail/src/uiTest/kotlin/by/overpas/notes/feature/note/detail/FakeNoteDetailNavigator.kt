package by.overpas.notes.feature.note.detail

class FakeNoteDetailNavigator : NoteDetailNavigator {

    var isNavigateBackCalled = false

    override fun navigateBack() {
        isNavigateBackCalled = true
    }
}
