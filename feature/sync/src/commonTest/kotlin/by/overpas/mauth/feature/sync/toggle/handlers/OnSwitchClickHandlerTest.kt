package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.feature.sync.SyncSheet
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Intent
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class OnSwitchClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val sut = OnSwitchClickHandler()

    @Test
    fun `an account on opens the turn off sheet`() =
        runTest(testDispatcher) {
            val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
                stateFlow = MutableStateFlow(State(account = GoogleAccount("me@example.com"))),
                context = testDispatcher,
            )
            val expected = listOf(Message.SheetChanged(SyncSheet.TurnOff))

            with(scope) { sut.runWith(Intent.OnSwitchClick) }
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `no account starts the sign in with no account hint`() =
        runTest(testDispatcher) {
            val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
                stateFlow = MutableStateFlow(State()),
                context = testDispatcher,
            )
            val expected = listOf(Action.StartSignIn(loginHint = null))

            with(scope) { sut.runWith(Intent.OnSwitchClick) }
            val actual = scope.forwardedActions

            assertEquals(expected, actual)
        }
}
