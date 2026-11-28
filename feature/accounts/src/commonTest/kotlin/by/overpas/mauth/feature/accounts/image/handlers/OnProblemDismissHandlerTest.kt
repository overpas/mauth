package by.overpas.mauth.feature.accounts.image.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Action
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Intent
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Label
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Message
import by.overpas.mauth.feature.accounts.image.AccountImageStore.State
import by.overpas.mauth.feature.accounts.image.ImageProblem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnProblemDismissHandlerTest {

    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(problem = ImageProblem.NoCode)),
            context = StandardTestDispatcher(),
        )
    private val sut = OnProblemDismissHandler()

    @Test
    fun `problem is cleared`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.ProblemCleared)

            sut.runWith(Intent.OnProblemDismiss)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
