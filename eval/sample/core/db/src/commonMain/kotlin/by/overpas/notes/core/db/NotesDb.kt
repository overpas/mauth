package by.overpas.notes.core.db

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

interface NotesDb {

    fun all(): Flow<List<Note>>

    suspend fun get(id: Long): Note?

    suspend fun insert(content: String)

    suspend fun update(
        id: Long,
        content: String,
    )
}

internal class SqliteNotesDb(
    private val queries: NoteEntriesQueries,
    private val ioDispatcher: CoroutineDispatcher,
) : NotesDb {

    override fun all(): Flow<List<Note>> =
        queries.selectAll(::Note)
            .asFlow()
            .mapToList(ioDispatcher)

    override suspend fun get(id: Long): Note? =
        withContext(ioDispatcher) {
            queries.selectById(id, ::Note).executeAsOneOrNull()
        }

    override suspend fun insert(content: String) {
        withContext(ioDispatcher) {
            queries.insertNote(content)
        }
    }

    override suspend fun update(
        id: Long,
        content: String,
    ) {
        withContext(ioDispatcher) {
            queries.updateNote(content = content, id = id)
        }
    }
}
