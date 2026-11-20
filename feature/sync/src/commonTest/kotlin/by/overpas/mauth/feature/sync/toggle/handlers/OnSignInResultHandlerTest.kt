package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.google.GoogleException
import by.overpas.mauth.feature.sync.FakeGoogleAccountStore
import by.overpas.mauth.feature.sync.FakeGoogleSignIn
import by.overpas.mauth.feature.sync.FakeSyncStatusStore
import by.overpas.mauth.feature.sync.FakeSyncSwitch
import by.overpas.mauth.feature.sync.toggle.SignInCompletion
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

class OnSignInResultHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val accountStore = FakeGoogleAccountStore()
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = MutableStateFlow(State()),
        context = testDispatcher,
    )

    @Test
    fun `the request is cleared`() =
        runTest(testDispatcher) {
            val syncSwitch = FakeSyncSwitch(accountStore, FakeSyncStatusStore())
            val sut = OnSignInResultHandler(FakeGoogleSignIn(), SignInCompletion(syncSwitch))
            val expected = Message.SignInRequested(null)

            with(scope) { sut.runWith(Intent.OnSignInResult(Result.success("token"))) }
            val actual = scope.dispatchedMessages.first()

            assertEquals(expected, actual)
        }

    @Test
    fun `a token is finished into the account`() =
        runTest(testDispatcher) {
            val signIn = FakeGoogleSignIn()
            val syncSwitch = FakeSyncSwitch(accountStore, FakeSyncStatusStore())
            val sut = OnSignInResultHandler(signIn, SignInCompletion(syncSwitch))
            val expected = listOf("token") to "me@example.com"

            with(scope) { sut.runWith(Intent.OnSignInResult(Result.success("token"))) }
            testScheduler.advanceUntilIdle()
            val actual = signIn.finishedTokens.toList() to accountStore.email.first()

            assertEquals(expected, actual)
        }

    @Test
    fun `a refused result shows that access was not given`() =
        runTest(testDispatcher) {
            val refusal = GoogleException.NoAccess()
            val syncSwitch = FakeSyncSwitch(accountStore, FakeSyncStatusStore())
            val sut = OnSignInResultHandler(FakeGoogleSignIn(), SignInCompletion(syncSwitch))
            val expected = Message.AccessRefusedChanged(isRefused = true)

            with(scope) { sut.runWith(Intent.OnSignInResult(Result.failure(refusal))) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages.last()

            assertEquals(expected, actual)
        }
}
