package by.overpas.notes.feature.note.detail

import by.overpas.notes.core.db.Note
import by.overpas.notes.core.db.NotesDb
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeNotesDb(notes: List<Note> = emptyList()) : NotesDb {

    private val notesFlow = MutableStateFlow(notes)

    val notes: List<Note>
        get() = notesFlow.value

    override fun all(): Flow<List<Note>> =
        notesFlow

    override suspend fun get(id: Long): Note? =
        notesFlow.value.find { it.id == id }

    override suspend fun insert(content: String) =
        Unit

    override suspend fun update(
        id: Long,
        content: String,
    ) {
        notesFlow.value = notesFlow.value.map { note ->
            if (note.id == id) note.copy(content = content) else note
        }
    }
}
