package by.overpas.notes.feature.add.note

import by.overpas.notes.core.db.Note
import by.overpas.notes.core.db.NotesDb
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeNotesDb : NotesDb {

    val insertedContents: List<String>
        field = mutableListOf()

    override fun all(): Flow<List<Note>> =
        flowOf(emptyList())

    override suspend fun get(id: Long): Note? =
        null

    override suspend fun insert(content: String) {
        insertedContents += content
    }

    override suspend fun update(
        id: Long,
        content: String,
    ) =
        Unit
}
