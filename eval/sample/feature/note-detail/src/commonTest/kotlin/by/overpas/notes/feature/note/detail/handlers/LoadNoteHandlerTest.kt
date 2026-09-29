package by.overpas.notes.feature.note.detail.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.notes.core.db.Note
import by.overpas.notes.feature.note.detail.FakeNotesDb
import by.overpas.notes.feature.note.detail.NoteDetailStore.Action
import by.overpas.notes.feature.note.detail.NoteDetailStore.Label
import by.overpas.notes.feature.note.detail.NoteDetailStore.Message
import by.overpas.notes.feature.note.detail.NoteDetailStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertTrue

class LoadNoteHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val sut = LoadNoteHandler(FakeNotesDb(listOf(Note(id = 1L, content = "Draft"))))

    @Test
    fun `ContentLoaded Message is dispatched for a stored note`() =
        with(
            TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
                stateFlow = MutableStateFlow(State(noteId = 1L)),
                context = testDispatcher,
            ),
        ) {
            val expected = Message.ContentLoaded("Draft")

            sut.runWith(Action.LoadNote)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `nothing is dispatched for an unknown note`() =
        with(
            TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
                stateFlow = MutableStateFlow(State(noteId = 42L)),
                context = testDispatcher,
            ),
        ) {
            sut.runWith(Action.LoadNote)
            testDispatcher.scheduler.advanceUntilIdle()
            val isNothingDispatched = dispatchedMessages.isEmpty()

            assertTrue(isNothingDispatched)
        }
}
