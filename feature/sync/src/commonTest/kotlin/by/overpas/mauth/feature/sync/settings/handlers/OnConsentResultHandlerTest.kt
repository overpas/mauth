package by.overpas.mauth.feature.sync.settings.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.feature.sync.FakeGoogleSignIn
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Action
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Intent
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Label
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class OnConsentResultHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = MutableStateFlow(State()),
        context = testDispatcher,
    )

    @Test
    fun `the request is cleared`() =
        runTest(testDispatcher) {
            val sut = OnConsentResultHandler(FakeGoogleSignIn())
            val expected = listOf(Message.SignInRequested(null))

            with(
                scope,
            ) { sut.runWith(Intent.OnConsentResult(Result.success(AccessToken("token")))) }
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `the account of a token is completed`() =
        runTest(testDispatcher) {
            val googleSignIn = FakeGoogleSignIn()
            val sut = OnConsentResultHandler(googleSignIn)
            val expected = listOf(AccessToken("token")) to
                listOf(Action.CompleteSignIn(Result.success(GoogleAccount("me@example.com"))))

            with(
                scope,
            ) { sut.runWith(Intent.OnConsentResult(Result.success(AccessToken("token")))) }
            testScheduler.advanceUntilIdle()
            val actual = googleSignIn.completed.toList() to scope.forwardedActions

            assertEquals(expected, actual)
        }

    @Test
    fun `a refused result is completed with no account lookup`() =
        runTest(testDispatcher) {
            val refusal = GoogleException.NoAccess()
            val googleSignIn = FakeGoogleSignIn()
            val sut = OnConsentResultHandler(googleSignIn)
            val expected = emptyList<AccessToken>() to
                listOf(Action.CompleteSignIn(Result.failure(refusal)))

            with(scope) { sut.runWith(Intent.OnConsentResult(Result.failure(refusal))) }
            testScheduler.advanceUntilIdle()
            val actual = googleSignIn.completed.toList() to scope.forwardedActions

            assertEquals(expected, actual)
        }
}
