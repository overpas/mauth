package by.overpas.notes

import by.overpas.notes.feature.note.detail.NoteDetailComponent
import by.overpas.notes.feature.note.detail.NoteDetailState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeNoteDetailComponent : NoteDetailComponent {

    override val state: StateFlow<NoteDetailState> = MutableStateFlow(NoteDetailState())

    override fun onContentChange(content: String) =
        Unit

    override fun onBackClick() =
        Unit
}
