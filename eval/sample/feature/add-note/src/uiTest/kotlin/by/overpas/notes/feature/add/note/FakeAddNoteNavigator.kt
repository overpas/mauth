package by.overpas.notes.feature.add.note

class FakeAddNoteNavigator : AddNoteNavigator {

    var isCloseCalled = false

    override fun close() {
        isCloseCalled = true
    }
}
