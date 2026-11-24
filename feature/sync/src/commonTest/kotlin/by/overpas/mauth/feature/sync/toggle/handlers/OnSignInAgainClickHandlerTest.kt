package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.google.account.GoogleAccount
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

class OnSignInAgainClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = MutableStateFlow(State(account = GoogleAccount("me@example.com"))),
        context = testDispatcher,
    )

    @Test
    fun `the sign in starts with the account of the device`() =
        runTest(testDispatcher) {
            val sut = OnSignInAgainClickHandler()
            val expected = listOf(Action.StartSignIn(loginHint = GoogleAccount("me@example.com")))

            with(scope) { sut.runWith(Intent.OnSignInAgainClick) }
            val actual = scope.forwardedActions

            assertEquals(expected, actual)
        }
}
