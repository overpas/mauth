package by.overpas.mauth.feature.sync.settings.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.google.signin.SignInStep
import by.overpas.mauth.feature.sync.FakeGoogleSignIn
import by.overpas.mauth.feature.sync.SignInRequest
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Action
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Label
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class StartSignInHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = MutableStateFlow(State()),
        context = testDispatcher,
    )

    @Test
    fun `a sign in that needs the consent requests it with the hint`() =
        runTest(testDispatcher) {
            val signIn = FakeGoogleSignIn(Result.success(SignInStep.ConsentNeeded))
            val sut = StartSignInHandler(signIn)
            val expected = listOf(
                Message.AccessRefusedChanged(isRefused = false),
                Message.SignInRequested(SignInRequest(loginHint = GoogleAccount("me@example.com"))),
            ) to listOf<GoogleAccount?>(GoogleAccount("me@example.com"))

            with(
                scope,
            ) { sut.runWith(Action.StartSignIn(loginHint = GoogleAccount("me@example.com"))) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages to signIn.hints

            assertEquals(expected, actual)
        }

    @Test
    fun `a sign in starts with the hint`() =
        runTest(testDispatcher) {
            val signIn = FakeGoogleSignIn()
            val sut = StartSignInHandler(signIn)
            val expected = listOf<GoogleAccount?>(GoogleAccount("me@example.com"))

            with(
                scope,
            ) { sut.runWith(Action.StartSignIn(loginHint = GoogleAccount("me@example.com"))) }
            testScheduler.advanceUntilIdle()
            val actual = signIn.hints

            assertEquals(expected, actual)
        }

    @Test
    fun `an account that is signed in is completed`() =
        runTest(testDispatcher) {
            val sut = StartSignInHandler(FakeGoogleSignIn())
            val expected = listOf(
                Action.CompleteSignIn(Result.success(GoogleAccount("me@example.com"))),
            )

            with(scope) { sut.runWith(Action.StartSignIn(loginHint = null)) }
            testScheduler.advanceUntilIdle()
            val actual = scope.forwardedActions

            assertEquals(expected, actual)
        }

    @Test
    fun `a refused sign in is completed`() =
        runTest(testDispatcher) {
            val refusal = GoogleException.NoAccess()
            val sut = StartSignInHandler(FakeGoogleSignIn(Result.failure(refusal)))
            val expected = listOf(Action.CompleteSignIn(Result.failure(refusal)))

            with(scope) { sut.runWith(Action.StartSignIn(loginHint = null)) }
            testScheduler.advanceUntilIdle()
            val actual = scope.forwardedActions

            assertEquals(expected, actual)
        }
}
