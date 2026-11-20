package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.google.GoogleException
import by.overpas.mauth.core.sync.SyncStatus
import by.overpas.mauth.feature.sync.FakeGoogleAccountStore
import by.overpas.mauth.feature.sync.FakeGoogleSignIn
import by.overpas.mauth.feature.sync.FakeSyncRunner
import by.overpas.mauth.feature.sync.FakeSyncStatusStore
import by.overpas.mauth.feature.sync.FakeSyncSwitch
import by.overpas.mauth.feature.sync.LastSync
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Intent
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import by.overpas.mauth.feature.sync.toggle.signInCompletion
import by.overpas.mauth.feature.sync.toggle.syncStateLoader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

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
            val sut = OnSignInResultHandler(FakeGoogleSignIn(), signInCompletion(syncSwitch))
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
            val sut = OnSignInResultHandler(signIn, signInCompletion(syncSwitch))
            val expected = listOf("token") to "me@example.com"

            with(scope) { sut.runWith(Intent.OnSignInResult(Result.success("token"))) }
            testScheduler.advanceUntilIdle()
            val actual = signIn.finishedTokens.toList() to accountStore.email()

            assertEquals(expected, actual)
        }

    @Test
    fun `a refused result shows that access was not given`() =
        runTest(testDispatcher) {
            val refusal = GoogleException.NoAccess()
            val syncSwitch = FakeSyncSwitch(accountStore, FakeSyncStatusStore())
            val sut = OnSignInResultHandler(FakeGoogleSignIn(), signInCompletion(syncSwitch))
            val expected = Message.AccessRefusedChanged(isRefused = true)

            with(scope) { sut.runWith(Intent.OnSignInResult(Result.failure(refusal))) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages.last()

            assertEquals(expected, actual)
        }

    @Test
    fun `the first sync runs after the account is saved`() =
        runTest(testDispatcher) {
            val emailsAtSync = mutableListOf<String?>()
            val syncSwitch = FakeSyncSwitch(accountStore, FakeSyncStatusStore())
            val sut = OnSignInResultHandler(
                FakeGoogleSignIn(),
                signInCompletion(
                    syncSwitch = syncSwitch,
                    syncRunner = FakeSyncRunner(sync = { emailsAtSync += accountStore.email() }),
                ),
            )
            val expected = listOf<String?>("me@example.com")

            with(scope) { sut.runWith(Intent.OnSignInResult(Result.success("token"))) }
            testScheduler.advanceUntilIdle()
            val actual = emailsAtSync.toList()

            assertEquals(expected, actual)
        }

    @Test
    fun `the switch is on before the first sync and its result is shown after it`() =
        runTest(testDispatcher) {
            val now = Instant.fromEpochSeconds(1_800_000_000L)
            val statusStore = FakeSyncStatusStore()
            val syncSwitch = FakeSyncSwitch(accountStore, statusStore)
            val sut = OnSignInResultHandler(
                FakeGoogleSignIn(),
                signInCompletion(
                    syncSwitch = syncSwitch,
                    syncRunner = FakeSyncRunner(sync = { statusStore.recordSuccess(now) }),
                    loader = syncStateLoader(
                        accountStore = accountStore,
                        statusStore = statusStore,
                        now = now,
                    ),
                ),
            )
            val notSynced = SyncStatus(lastSync = null, error = null)
            val expected = listOf(
                Message.SignInRequested(null),
                Message.AccessRefusedChanged(isRefused = false),
                Message.AccountChanged("me@example.com"),
                Message.StatusChanged(notSynced, lastSync = null),
                Message.AccountChanged("me@example.com"),
                Message.StatusChanged(SyncStatus(lastSync = now, error = null), LastSync.JustNow),
            )

            with(scope) { sut.runWith(Intent.OnSignInResult(Result.success("token"))) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }
}
