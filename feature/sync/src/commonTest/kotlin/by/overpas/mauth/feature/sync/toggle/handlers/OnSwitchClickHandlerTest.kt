package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.google.GoogleException
import by.overpas.mauth.feature.sync.FakeGoogleAccountStore
import by.overpas.mauth.feature.sync.FakeGoogleSignIn
import by.overpas.mauth.feature.sync.FakeSyncStatusStore
import by.overpas.mauth.feature.sync.FakeSyncSwitch
import by.overpas.mauth.feature.sync.SignInRequest
import by.overpas.mauth.feature.sync.SyncSheet
import by.overpas.mauth.feature.sync.toggle.SignInCompletion
import by.overpas.mauth.feature.sync.toggle.SignInStarter
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Intent
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class OnSwitchClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val accountStore = FakeGoogleAccountStore()

    @Test
    fun `an account on opens the turn off sheet`() =
        runTest(testDispatcher) {
            val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
                stateFlow = MutableStateFlow(State(email = "me@example.com")),
                context = testDispatcher,
            )
            val syncSwitch = FakeSyncSwitch(accountStore, FakeSyncStatusStore())
            val sut = OnSwitchClickHandler(
                SignInStarter(FakeGoogleSignIn(), SignInCompletion(syncSwitch)),
            )
            val expected = listOf(Message.SheetChanged(SyncSheet.TurnOff))

            with(scope) { sut.runWith(Intent.OnSwitchClick) }
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `no account signs in and keeps the account`() =
        runTest(testDispatcher) {
            val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
                stateFlow = MutableStateFlow(State()),
                context = testDispatcher,
            )
            val syncSwitch = FakeSyncSwitch(accountStore, FakeSyncStatusStore())
            val sut = OnSwitchClickHandler(
                SignInStarter(FakeGoogleSignIn(), SignInCompletion(syncSwitch)),
            )
            val expected = "me@example.com"

            with(scope) { sut.runWith(Intent.OnSwitchClick) }
            testScheduler.advanceUntilIdle()
            val actual = accountStore.email.first()

            assertEquals(expected, actual)
        }

    @Test
    fun `a refused sign in shows that access was not given`() =
        runTest(testDispatcher) {
            val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
                stateFlow = MutableStateFlow(State()),
                context = testDispatcher,
            )
            val refusal = GoogleException.NoAccess()
            val syncSwitch = FakeSyncSwitch(accountStore, FakeSyncStatusStore())
            val sut = OnSwitchClickHandler(
                SignInStarter(
                    FakeGoogleSignIn(Result.failure(refusal)),
                    SignInCompletion(syncSwitch),
                ),
            )
            val expected = listOf(
                Message.AccessRefusedChanged(isRefused = false),
                Message.AccessRefusedChanged(isRefused = true),
            )

            with(scope) { sut.runWith(Intent.OnSwitchClick) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `a platform with a launcher requests the sign in`() =
        runTest(testDispatcher) {
            val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
                stateFlow = MutableStateFlow(State()),
                context = testDispatcher,
            )
            val signIn = FakeGoogleSignIn(isLauncherRequired = true)
            val syncSwitch = FakeSyncSwitch(accountStore, FakeSyncStatusStore())
            val sut = OnSwitchClickHandler(SignInStarter(signIn, SignInCompletion(syncSwitch)))
            val expected = listOf(
                Message.AccessRefusedChanged(isRefused = false),
                Message.SignInRequested(SignInRequest(loginHint = null)),
            ) to emptyList<String?>()

            with(scope) { sut.runWith(Intent.OnSwitchClick) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages to signIn.hints

            assertEquals(expected, actual)
        }
}
