package by.overpas.notes.feature.note.detail.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.notes.core.db.Note
import by.overpas.notes.feature.note.detail.FakeNotesDb
import by.overpas.notes.feature.note.detail.NoteDetailStore.Action
import by.overpas.notes.feature.note.detail.NoteDetailStore.Intent
import by.overpas.notes.feature.note.detail.NoteDetailStore.Label
import by.overpas.notes.feature.note.detail.NoteDetailStore.Message
import by.overpas.notes.feature.note.detail.NoteDetailStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class OnContentChangeHandlerTest {

    private val notesDb = FakeNotesDb(listOf(Note(id = 1L, content = "Draft")))
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(noteId = 1L, content = "Draft")),
            context = testDispatcher,
        )
    private val sut = OnContentChangeHandler(notesDb)

    @Test
    fun `ContentChanged Message is dispatched with the typed content`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.ContentChanged("Final")

            sut.runWith(Intent.OnContentChange("Final"))
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `typed content is saved to NotesDb`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Note(id = 1L, content = "Final"))

            sut.runWith(Intent.OnContentChange("Final"))
            testDispatcher.scheduler.advanceUntilIdle()

            assertEquals(expected, notesDb.notes)
        }
}
