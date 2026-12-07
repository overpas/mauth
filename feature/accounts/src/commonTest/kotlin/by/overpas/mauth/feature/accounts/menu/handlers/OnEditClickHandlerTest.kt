package by.overpas.mauth.feature.accounts.menu.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.Intent
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.Label
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.Message
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class OnEditClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow(State(menuAccountId = "id"))
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = OnEditClickHandler()

    @Test
    fun `Message MenuClosed dispatched on OnEditClick Intent`() =
        with(testSafeCoroutineExecutorScope) {
            sut.runWith(Intent.OnEditClick)

            assertContains(dispatchedMessages, Message.MenuClosed)
        }

    @Test
    fun `navigation to the edit screen is published with the menu account id`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Label.NavigateToEdit(accountId = "id")

            sut.runWith(Intent.OnEditClick)

            assertContains(publishedLabels, expected)
        }

    @Test
    fun `nothing happens without a menu`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(menuAccountId = null)
            val expected = emptyList<Label>() to emptyList<Message>()

            sut.runWith(Intent.OnEditClick)
            val actual = publishedLabels to dispatchedMessages

            assertEquals(expected, actual)
        }
}
