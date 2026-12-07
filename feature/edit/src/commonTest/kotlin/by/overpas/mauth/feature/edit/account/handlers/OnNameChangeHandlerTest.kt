package by.overpas.mauth.feature.edit.account.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.edit.account.EditAccountStore.Action
import by.overpas.mauth.feature.edit.account.EditAccountStore.Intent
import by.overpas.mauth.feature.edit.account.EditAccountStore.Label
import by.overpas.mauth.feature.edit.account.EditAccountStore.Message
import by.overpas.mauth.feature.edit.account.EditAccountStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class OnNameChangeHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = MutableStateFlow(State(accountId = "github-id")),
        context = testDispatcher,
    )
    private val sut = OnNameChangeHandler()

    @Test
    fun `the name is dispatched`() =
        with(scope) {
            val expected = Message.NameChanged("octocat")

            sut.runWith(Intent.OnNameChange("octocat"))
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `a blank name shows the name error`() =
        with(scope) {
            val expected = Message.NameErrorChanged(isShown = true)

            sut.runWith(Intent.OnNameChange("   "))
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `a name with text removes the name error`() =
        with(scope) {
            val expected = Message.NameErrorChanged(isShown = false)

            sut.runWith(Intent.OnNameChange("octocat"))
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `the input is checked again`() =
        with(scope) {
            val expected = listOf<Action>(Action.CheckInput)

            sut.runWith(Intent.OnNameChange("octocat"))
            testDispatcher.scheduler.advanceUntilIdle()
            val actual = forwardedActions

            assertEquals(expected, actual)
        }
}
