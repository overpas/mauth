package by.overpas.notes.feature.note.list.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.notes.core.db.Note
import by.overpas.notes.feature.note.list.FakeNotesDb
import by.overpas.notes.feature.note.list.NoteItem
import by.overpas.notes.feature.note.list.NoteListStore.Action
import by.overpas.notes.feature.note.list.NoteListStore.Label
import by.overpas.notes.feature.note.list.NoteListStore.Message
import by.overpas.notes.feature.note.list.NoteListStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class ObserveNotesHandlerTest {

    private val notesDb = FakeNotesDb(listOf(Note(id = 1L, content = "Buy milk")))
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State()),
            context = testDispatcher,
        )
    private val sut = ObserveNotesHandler(notesDb)

    @Test
    fun `Message NotesUpdated dispatched with the stored notes`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.NotesUpdated(listOf(NoteItem(id = 1L, content = "Buy milk")))

            sut.runWith(Action.ObserveNotes)
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `notes of a new emission replace the previous ones`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.NotesUpdated(listOf(NoteItem(id = 2L, content = "Call mum")))

            sut.runWith(Action.ObserveNotes)
            testDispatcher.scheduler.runCurrent()
            notesDb.update(listOf(Note(id = 2L, content = "Call mum")))
            testDispatcher.scheduler.runCurrent()
            val actual = dispatchedMessages.last()

            assertEquals(expected, actual)
        }
}
