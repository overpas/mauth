package by.overpas.notes.core.db

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import java.util.Properties
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class SqliteNotesDbTest {

    private val sqlDriver = JdbcSqliteDriver(
        url = JdbcSqliteDriver.IN_MEMORY,
        properties = Properties(),
        schema = NotesDatabase.Schema,
    )
    private val testDispatcher = UnconfinedTestDispatcher()

    private val sut = SqliteNotesDb(
        queries = NotesDatabase(sqlDriver).noteEntriesQueries,
        ioDispatcher = testDispatcher,
    )

    @AfterTest
    fun tearDown() {
        sqlDriver.close()
    }

    @Test
    fun `all is empty by default`() =
        runTest(testDispatcher) {
            val expected = emptyList<Note>()

            val actual = sut.all().first()

            assertEquals(expected, actual)
        }

    @Test
    fun `inserted note is stored`() =
        runTest(testDispatcher) {
            val expected = listOf(Note(id = 1L, content = "Buy milk"))

            sut.insert("Buy milk")
            val actual = sut.all().first()

            assertEquals(expected, actual)
        }

    @Test
    fun `notes are ordered newest first`() =
        runTest(testDispatcher) {
            val expected = listOf("Second", "First")

            sut.insert("First")
            sut.insert("Second")
            val actual = sut.all().first().map { it.content }

            assertEquals(expected, actual)
        }

    @Test
    fun `updated note keeps its id`() =
        runTest(testDispatcher) {
            val expected = listOf(Note(id = 1L, content = "Final"))
            sut.insert("Draft")

            sut.update(id = 1L, content = "Final")
            val actual = sut.all().first()

            assertEquals(expected, actual)
        }

    @Test
    fun `get returns the stored note`() =
        runTest(testDispatcher) {
            val expected = Note(id = 1L, content = "Buy milk")
            sut.insert("Buy milk")

            val actual = sut.get(1L)

            assertEquals(expected, actual)
        }

    @Test
    fun `get returns null for an unknown id`() =
        runTest(testDispatcher) {
            val actual = sut.get(42L)

            assertNull(actual)
        }
}
