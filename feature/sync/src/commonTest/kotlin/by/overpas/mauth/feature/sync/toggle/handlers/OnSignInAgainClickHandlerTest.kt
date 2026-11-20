package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.sync.FakeGoogleAccountStore
import by.overpas.mauth.feature.sync.FakeGoogleSignIn
import by.overpas.mauth.feature.sync.FakeSyncStatusStore
import by.overpas.mauth.feature.sync.FakeSyncSwitch
import by.overpas.mauth.feature.sync.SignInRequest
import by.overpas.mauth.feature.sync.toggle.SignInStarter
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Intent
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import by.overpas.mauth.feature.sync.toggle.signInCompletion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class OnSignInAgainClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = MutableStateFlow(State(email = "me@example.com")),
        context = testDispatcher,
    )

    @Test
    fun `the sign in uses the account of the device`() =
        runTest(testDispatcher) {
            val signIn = FakeGoogleSignIn()
            val syncSwitch = FakeSyncSwitch(FakeGoogleAccountStore(), FakeSyncStatusStore())
            val sut = OnSignInAgainClickHandler(SignInStarter(signIn, signInCompletion(syncSwitch)))
            val expected = listOf<String?>("me@example.com")

            with(scope) { sut.runWith(Intent.OnSignInAgainClick) }
            testScheduler.advanceUntilIdle()
            val actual = signIn.hints

            assertEquals(expected, actual)
        }

    @Test
    fun `a platform with a launcher requests the sign in with the account`() =
        runTest(testDispatcher) {
            val signIn = FakeGoogleSignIn(isLauncherRequired = true)
            val syncSwitch = FakeSyncSwitch(FakeGoogleAccountStore(), FakeSyncStatusStore())
            val sut = OnSignInAgainClickHandler(SignInStarter(signIn, signInCompletion(syncSwitch)))
            val expected = Message.SignInRequested(SignInRequest(loginHint = "me@example.com"))

            with(scope) { sut.runWith(Intent.OnSignInAgainClick) }
            val actual = scope.dispatchedMessages.last()

            assertEquals(expected, actual)
        }
}
