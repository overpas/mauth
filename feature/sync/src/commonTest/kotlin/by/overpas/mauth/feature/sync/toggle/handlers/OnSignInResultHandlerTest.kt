package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.google.GoogleException
import by.overpas.mauth.feature.sync.FakeGoogleUserInfoApi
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

class OnSignInResultHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = MutableStateFlow(State()),
        context = testDispatcher,
    )

    @Test
    fun `the request is cleared`() =
        runTest(testDispatcher) {
            val sut = OnSignInResultHandler(FakeGoogleUserInfoApi())
            val expected = listOf(Message.SignInRequested(null))

            with(scope) { sut.runWith(Intent.OnSignInResult(Result.success("token"))) }
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `the email of a token is completed`() =
        runTest(testDispatcher) {
            val googleUserInfoApi = FakeGoogleUserInfoApi()
            val sut = OnSignInResultHandler(googleUserInfoApi)
            val expected = listOf("token") to
                listOf(Action.CompleteSignIn(Result.success("me@example.com")))

            with(scope) { sut.runWith(Intent.OnSignInResult(Result.success("token"))) }
            testScheduler.advanceUntilIdle()
            val actual = googleUserInfoApi.accessTokens.toList() to scope.forwardedActions

            assertEquals(expected, actual)
        }

    @Test
    fun `a refused result is completed with no email lookup`() =
        runTest(testDispatcher) {
            val refusal = GoogleException.NoAccess()
            val googleUserInfoApi = FakeGoogleUserInfoApi()
            val sut = OnSignInResultHandler(googleUserInfoApi)
            val expected = emptyList<String>() to
                listOf(Action.CompleteSignIn(Result.failure(refusal)))

            with(scope) { sut.runWith(Intent.OnSignInResult(Result.failure(refusal))) }
            testScheduler.advanceUntilIdle()
            val actual = googleUserInfoApi.accessTokens.toList() to scope.forwardedActions

            assertEquals(expected, actual)
        }
}
