package by.overpas.notes

import by.overpas.notes.db.Note
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeNotesRepository(initial: List<Note> = emptyList()) : NotesRepository {

    private val state = MutableStateFlow(initial)

    override fun notes(): Flow<List<Note>> =
        state

    override suspend fun add(content: String) {
        val id = (state.value.maxOfOrNull { it.id } ?: 0L) + 1L
        state.value = listOf(Note(id = id, content = content)) + state.value
    }

    override suspend fun update(
        id: Long,
        content: String,
    ) {
        state.value = state.value.map { if (it.id == id) it.copy(content = content) else it }
    }
}
