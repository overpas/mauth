package by.overpas.mauth.feature.accounts.more.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.more.MoreMenuStore.Intent
import by.overpas.mauth.feature.accounts.more.MoreMenuStore.Label
import by.overpas.mauth.feature.accounts.more.MoreMenuStore.Message
import by.overpas.mauth.feature.accounts.more.MoreMenuStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnMoreDismissHandlerTest {

    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
            stateFlow = MutableStateFlow(State(isMenuOpen = true)),
            context = StandardTestDispatcher(),
        )
    private val sut = OnMoreDismissHandler()

    @Test
    fun `menu closes`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.MenuClosed)

            sut.runWith(Intent.OnMoreDismiss)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `export screen does not open`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = emptyList<Label>()

            sut.runWith(Intent.OnMoreDismiss)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
