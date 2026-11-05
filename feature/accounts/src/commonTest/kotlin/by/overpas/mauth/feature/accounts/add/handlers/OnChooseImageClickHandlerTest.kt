package by.overpas.mauth.feature.accounts.add.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Intent
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Label
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Message
import by.overpas.mauth.feature.accounts.add.AccountAddStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnChooseImageClickHandlerTest {

    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
            stateFlow = MutableStateFlow(State(isMenuOpen = true)),
            context = StandardTestDispatcher(),
        )
    private val sut = OnChooseImageClickHandler()

    @Test
    fun `menu closes`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.MenuClosed)

            sut.runWith(Intent.OnChooseImageClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `image is requested`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Label.RequestImage)

            sut.runWith(Intent.OnChooseImageClick)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
