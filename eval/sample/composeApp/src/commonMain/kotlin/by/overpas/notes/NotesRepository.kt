package by.overpas.notes

import by.overpas.notes.db.Note
import kotlinx.coroutines.flow.Flow

interface NotesRepository {

    fun notes(): Flow<List<Note>>

    suspend fun add(content: String)

    suspend fun update(
        id: Long,
        content: String,
    )
}
