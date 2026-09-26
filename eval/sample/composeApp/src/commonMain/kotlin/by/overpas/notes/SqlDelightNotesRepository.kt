package by.overpas.notes

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.db.SqlDriver
import by.overpas.notes.db.Note
import by.overpas.notes.db.NotesDatabase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class SqlDelightNotesRepository(
    private val driver: SqlDriver,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) : NotesRepository,
    AutoCloseable {

    private val queries = NotesDatabase(driver).notesQueries

    override fun notes(): Flow<List<Note>> =
        queries.selectAll().asFlow().mapToList(dispatcher)

    override suspend fun add(content: String) {
        withContext(dispatcher) { queries.insertNote(content) }
    }

    override suspend fun update(
        id: Long,
        content: String,
    ) {
        withContext(dispatcher) { queries.updateNote(content = content, id = id) }
    }

    override fun close() {
        driver.close()
    }
}
