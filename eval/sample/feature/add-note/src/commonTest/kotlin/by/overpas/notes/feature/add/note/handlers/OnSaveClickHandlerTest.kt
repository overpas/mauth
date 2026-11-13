package by.overpas.notes.feature.add.note.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.notes.feature.add.note.AddNoteStore.Intent
import by.overpas.notes.feature.add.note.AddNoteStore.Label
import by.overpas.notes.feature.add.note.AddNoteStore.Message
import by.overpas.notes.feature.add.note.AddNoteStore.State
import by.overpas.notes.feature.add.note.FakeNotesDb
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class OnSaveClickHandlerTest {

    private val notesDb = FakeNotesDb()
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
            stateFlow = MutableStateFlow(State(content = "Buy milk")),
            context = testDispatcher,
        )
    private val sut = OnSaveClickHandler(notesDb)

    @Test
    fun `content is inserted into NotesDb`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf("Buy milk")

            sut.runWith(Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()

            assertEquals(expected, notesDb.insertedContents)
        }

    @Test
    fun `Saved Label is published`() =
        with(testSafeCoroutineExecutorScope) {
            sut.runWith(Intent.OnSaveClick)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(publishedLabels, Label.Saved)
        }
}
