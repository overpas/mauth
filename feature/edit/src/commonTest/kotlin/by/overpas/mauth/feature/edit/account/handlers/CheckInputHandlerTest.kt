package by.overpas.mauth.feature.edit.account.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.edit.account.EditAccountStore.Action
import by.overpas.mauth.feature.edit.account.EditAccountStore.Label
import by.overpas.mauth.feature.edit.account.EditAccountStore.Message
import by.overpas.mauth.feature.edit.account.EditAccountStore.State
import by.overpas.mauth.feature.edit.account.EditAccountStore.StoredAccount
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

class CheckInputHandlerTest {

    private val stateFlow = MutableStateFlow(
        State(
            accountId = "github-id",
            name = "octocat",
            issuer = "GitHub",
            note = "work",
            stored = StoredAccount(name = "octocat", issuer = "GitHub", note = "work"),
        ),
    )
    private val testDispatcher = StandardTestDispatcher()
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = stateFlow,
        context = testDispatcher,
    )
    private val sut = CheckInputHandler()

    @Test
    fun `the stored values disable Save`() =
        with(scope) {
            val expected = Message.InputChecked(isSaveEnabled = false, isNameErrorShown = false)

            sut.runWith(Action.CheckInput)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `a changed name enables Save`() =
        with(scope) {
            stateFlow.value = stateFlow.value.copy(name = "octo")
            val expected = Message.InputChecked(isSaveEnabled = true, isNameErrorShown = false)

            sut.runWith(Action.CheckInput)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `a changed issuer enables Save`() =
        with(scope) {
            stateFlow.value = stateFlow.value.copy(issuer = "")
            val expected = Message.InputChecked(isSaveEnabled = true, isNameErrorShown = false)

            sut.runWith(Action.CheckInput)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `a changed note enables Save`() =
        with(scope) {
            stateFlow.value = stateFlow.value.copy(note = "home")
            val expected = Message.InputChecked(isSaveEnabled = true, isNameErrorShown = false)

            sut.runWith(Action.CheckInput)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `a blank name disables Save`() =
        with(scope) {
            stateFlow.value = stateFlow.value.copy(name = "  ", issuer = "")
            val expected = Message.InputChecked(isSaveEnabled = false, isNameErrorShown = true)

            sut.runWith(Action.CheckInput)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `an account that is not loaded disables Save`() =
        with(scope) {
            stateFlow.value = stateFlow.value.copy(name = "octo", stored = null)
            val expected = Message.InputChecked(isSaveEnabled = false, isNameErrorShown = false)

            sut.runWith(Action.CheckInput)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `a blank name after a change shows the name error`() =
        with(scope) {
            stateFlow.value = stateFlow.value.copy(name = "  ")
            val expected = Message.InputChecked(isSaveEnabled = false, isNameErrorShown = true)

            sut.runWith(Action.CheckInput)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `a name with text removes the name error`() =
        with(scope) {
            stateFlow.value = stateFlow.value.copy(name = "octo")
            val expected = Message.InputChecked(isSaveEnabled = true, isNameErrorShown = false)

            sut.runWith(Action.CheckInput)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `a stored blank name with a changed issuer shows the name error`() =
        with(scope) {
            stateFlow.value = stateFlow.value.copy(
                name = "",
                issuer = "GitLab",
                stored = StoredAccount(name = "", issuer = "GitHub", note = "work"),
            )
            val expected = Message.InputChecked(isSaveEnabled = false, isNameErrorShown = true)

            sut.runWith(Action.CheckInput)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `a stored blank name without a change shows no name error`() =
        with(scope) {
            stateFlow.value = stateFlow.value.copy(
                name = "",
                issuer = "GitHub",
                stored = StoredAccount(name = "", issuer = "GitHub", note = "work"),
            )
            val expected = Message.InputChecked(isSaveEnabled = false, isNameErrorShown = false)

            sut.runWith(Action.CheckInput)
            testDispatcher.scheduler.advanceUntilIdle()

            assertContains(dispatchedMessages, expected)
        }
}
