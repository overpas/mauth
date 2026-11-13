package by.overpas.notes.feature.note.detail.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.notes.feature.note.detail.NoteDetailStore.Action
import by.overpas.notes.feature.note.detail.NoteDetailStore.Intent
import by.overpas.notes.feature.note.detail.NoteDetailStore.Label
import by.overpas.notes.feature.note.detail.NoteDetailStore.Message
import by.overpas.notes.feature.note.detail.NoteDetailStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

class OnBackClickHandlerTest {

    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(noteId = 1L)),
            context = StandardTestDispatcher(),
        )
    private val sut = OnBackClickHandler()

    @Test
    fun `NavigateBack Label is published on OnBackClick Intent`() =
        with(testSafeCoroutineExecutorScope) {
            sut.runWith(Intent.OnBackClick)

            assertContains(publishedLabels, Label.NavigateBack)
        }
}
