package by.overpas.notes

import by.overpas.notes.db.Note
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class NotesRepositoryTest : NotesTestBase() {

    private val sut = SqlDelightNotesRepository(testDriver())

    @AfterTest
    fun tearDown() {
        sut.close()
    }

    @Test
    fun emptyByDefault() =
        runTest {
            val expected = emptyList<Note>()

            val actual = sut.notes().first()

            assertEquals(expected, actual)
        }

    @Test
    fun addedNoteIsStored() =
        runTest {
            val expected = listOf("Buy milk")

            sut.add("Buy milk")
            val actual = sut.notes().first().map { it.content }

            assertEquals(expected, actual)
        }

    @Test
    fun notesAreOrderedNewestFirst() =
        runTest {
            val expected = listOf("Second", "First")

            sut.add("First")
            sut.add("Second")
            val actual = sut.notes().first().map { it.content }

            assertEquals(expected, actual)
        }

    @Test
    fun updatedNoteKeepsItsId() =
        runTest {
            sut.add("Draft")
            val note = sut.notes().first().single()
            val expected = note.copy(content = "Final")

            sut.update(note.id, "Final")
            val actual = sut.notes().first().single()

            assertEquals(expected, actual)
        }
}
