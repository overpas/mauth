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

class OnAppLockSettingsClickHandlerTest {

    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
            stateFlow = MutableStateFlow(State(isMenuOpen = true, isAppLockAvailable = true)),
            context = StandardTestDispatcher(),
        )
    private val sut = OnAppLockSettingsClickHandler()

    @Test
    fun `menu closes`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.MenuClosed)

            sut.runWith(Intent.OnAppLockSettingsClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `app lock screen opens`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Label.NavigateToAppLockSettings)

            sut.runWith(Intent.OnAppLockSettingsClick)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
