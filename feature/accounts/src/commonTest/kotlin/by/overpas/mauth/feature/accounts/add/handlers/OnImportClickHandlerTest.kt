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

class OnImportClickHandlerTest {

    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
            stateFlow = MutableStateFlow(State(isMenuOpen = true)),
            context = StandardTestDispatcher(),
        )
    private val sut = OnImportClickHandler()

    @Test
    fun `menu closes`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.MenuClosed)

            sut.runWith(Intent.OnImportClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `import screen opens`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Label.NavigateToImport)

            sut.runWith(Intent.OnImportClick)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
