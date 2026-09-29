package by.overpas.notes

import by.overpas.notes.feature.add.note.AddNoteComponent
import by.overpas.notes.feature.add.note.AddNoteState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeAddNoteComponent : AddNoteComponent {

    override val state: StateFlow<AddNoteState> = MutableStateFlow(AddNoteState())

    override fun onContentChange(content: String) =
        Unit

    override fun onSaveClick() =
        Unit

    override fun onDismiss() =
        Unit
}
