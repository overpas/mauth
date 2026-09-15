package by.overpas.notes

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class NotesRepositoryTest : NotesTestBase() {

    @Test
    fun emptyByDefault() = runTest {
        val repository = SqlDelightNotesRepository(testDriver())

        assertEquals(emptyList(), repository.notes().first())
    }

    @Test
    fun addedNoteIsStored() = runTest {
        val repository = SqlDelightNotesRepository(testDriver())

        repository.add("Buy milk")

        assertEquals(listOf("Buy milk"), repository.notes().first().map { it.content })
    }

    @Test
    fun notesAreOrderedNewestFirst() = runTest {
        val repository = SqlDelightNotesRepository(testDriver())

        repository.add("First")
        repository.add("Second")

        assertEquals(listOf("Second", "First"), repository.notes().first().map { it.content })
    }

    @Test
    fun updatedNoteKeepsItsId() = runTest {
        val repository = SqlDelightNotesRepository(testDriver())
        repository.add("Draft")
        val note = repository.notes().first().single()

        repository.update(note.id, "Final")

        val updated = repository.notes().first().single()
        assertEquals(note.id, updated.id)
        assertEquals("Final", updated.content)
    }
}
