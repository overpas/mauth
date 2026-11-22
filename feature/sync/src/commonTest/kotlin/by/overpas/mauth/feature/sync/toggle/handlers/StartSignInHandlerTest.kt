package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.google.GoogleException
import by.overpas.mauth.feature.sync.FakeGoogleSignIn
import by.overpas.mauth.feature.sync.SignInRequest
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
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
    fun `a platform with a launcher requests the sign in with the hint`() =
        runTest(testDispatcher) {
            val signIn = FakeGoogleSignIn(isUiRequired = true)
            val sut = StartSignInHandler(signIn)
            val expected = listOf(
                Message.AccessRefusedChanged(isRefused = false),
                Message.SignInRequested(SignInRequest(loginHint = "me@example.com")),
            ) to emptyList<String?>()

            with(scope) { sut.runWith(Action.StartSignIn(loginHint = "me@example.com")) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages to signIn.hints

            assertEquals(expected, actual)
        }

    @Test
    fun `a platform with no launcher signs in with the hint`() =
        runTest(testDispatcher) {
            val signIn = FakeGoogleSignIn()
            val sut = StartSignInHandler(signIn)
            val expected = listOf<String?>("me@example.com")

            with(scope) { sut.runWith(Action.StartSignIn(loginHint = "me@example.com")) }
            testScheduler.advanceUntilIdle()
            val actual = signIn.hints

            assertEquals(expected, actual)
        }

    @Test
    fun `the result of the sign in is completed`() =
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
