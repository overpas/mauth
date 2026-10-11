package by.overpas.notes.feature.add.note

import kotlinx.coroutines.flow.MutableStateFlow

class FakeAddNoteNavigator : AddNoteNavigator {

    private val closed = MutableStateFlow(false)

    val isCloseCalled: Boolean
        get() = closed.value

    override fun close() {
        closed.value = true
    }
}
