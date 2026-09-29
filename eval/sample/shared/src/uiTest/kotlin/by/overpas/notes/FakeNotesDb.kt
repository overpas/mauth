package by.overpas.notes

import by.overpas.notes.core.db.Note
import by.overpas.notes.core.db.NotesDb
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeNotesDb(notes: List<Note> = emptyList()) : NotesDb {

    private val notesFlow = MutableStateFlow(notes)

    override fun all(): Flow<List<Note>> =
        notesFlow

    override suspend fun get(id: Long): Note? =
        notesFlow.value.find { it.id == id }

    override suspend fun insert(content: String) {
        val id = (notesFlow.value.maxOfOrNull { it.id } ?: 0L) + 1L
        notesFlow.value = listOf(Note(id = id, content = content)) + notesFlow.value
    }

    override suspend fun update(
        id: Long,
        content: String,
    ) {
        notesFlow.value = notesFlow.value.map { note ->
            if (note.id == id) note.copy(content = content) else note
        }
    }
}
