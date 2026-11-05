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

class OnChooseAnotherClickHandlerTest {

    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(problem = ImageProblem.Unreadable)),
            context = StandardTestDispatcher(),
        )
    private val sut = OnChooseAnotherClickHandler()

    @Test
    fun `problem is cleared and the picker is requested again`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.ProblemCleared, Message.PickerRequested)

            sut.runWith(Intent.OnChooseAnotherClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
