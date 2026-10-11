package by.overpas.notes.feature.note.detail

import kotlinx.coroutines.flow.MutableStateFlow

class FakeNoteDetailNavigator : NoteDetailNavigator {

    private val navigatedBack = MutableStateFlow(false)

    val isNavigateBackCalled: Boolean
        get() = navigatedBack.value

    override fun navigateBack() {
        navigatedBack.value = true
    }
}
