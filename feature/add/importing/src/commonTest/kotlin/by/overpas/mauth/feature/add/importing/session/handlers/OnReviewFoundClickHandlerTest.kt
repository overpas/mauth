package by.overpas.mauth.feature.add.importing.session.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Action
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Intent
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Label
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Message
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnReviewFoundClickHandlerTest {

    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(isMissingCodesShown = true)),
            context = StandardTestDispatcher(),
        )
    private val sut = OnReviewFoundClickHandler()

    @Test
    fun `missing codes sheet hides`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.MissingCodesHidden)

            sut.runWith(Intent.OnReviewFoundClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `review is prepared`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Action.PrepareReview)

            sut.runWith(Intent.OnReviewFoundClick)
            val actual = forwardedActions

            assertEquals(expected, actual)
        }
}
