package by.overpas.notes.feature.add.note.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.notes.feature.add.note.AddNoteStore.Intent
import by.overpas.notes.feature.add.note.AddNoteStore.Label
import by.overpas.notes.feature.add.note.AddNoteStore.Message
import by.overpas.notes.feature.add.note.AddNoteStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

class OnContentChangeHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
            stateFlow = MutableStateFlow(State()),
            context = testDispatcher,
        )
    private val sut = OnContentChangeHandler()

    @Test
    fun `ContentChanged Message is dispatched with the typed content`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.ContentChanged("Buy milk")

            sut.runWith(Intent.OnContentChange("Buy milk"))
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }
}
