package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.feature.sync.FakeGoogleAccountStore
import by.overpas.mauth.feature.sync.FakeSyncRequester
import by.overpas.mauth.feature.sync.FakeSyncStatusStore
import by.overpas.mauth.feature.sync.FakeSyncSwitch
import by.overpas.mauth.feature.sync.LastSync
import by.overpas.mauth.feature.sync.toggle.SyncOverview
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import by.overpas.mauth.feature.sync.toggle.syncOverviewLoader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class CompleteSignInHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val googleAccountStore = FakeGoogleAccountStore()
    private val syncStatusStore = FakeSyncStatusStore()
    private val syncSwitch = FakeSyncSwitch(googleAccountStore, syncStatusStore)
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = MutableStateFlow(State()),
        context = testDispatcher,
    )

    @Test
    fun `a refused sign in shows that access was not given`() =
        runTest(testDispatcher) {
            val refusal = GoogleException.NoAccess()
            val sut = CompleteSignInHandler(
                syncSwitch = syncSwitch,
                syncRequester = FakeSyncRequester(),
                syncOverviewLoader = syncOverviewLoader(googleAccountStore, syncStatusStore),
            )
            val expected = listOf(Message.AccessRefusedChanged(isRefused = true)) to null

            with(scope) { sut.runWith(Action.CompleteSignIn(Result.failure(refusal))) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages to googleAccountStore.read()

            assertEquals(expected, actual)
        }

    @Test
    fun `the first sync runs after the account is saved`() =
        runTest(testDispatcher) {
            val accountsAtSync = mutableListOf<GoogleAccount?>()
            val sut = CompleteSignInHandler(
                syncSwitch = syncSwitch,
                syncRequester = FakeSyncRequester(
                    sync = { accountsAtSync += googleAccountStore.read() },
                ),
                syncOverviewLoader = syncOverviewLoader(googleAccountStore, syncStatusStore),
            )
            val expected = listOf<GoogleAccount?>(GoogleAccount("me@example.com"))

            with(
                scope,
            ) {
                sut.runWith(
                    Action.CompleteSignIn(Result.success(GoogleAccount("me@example.com"))),
                )
            }
            testScheduler.advanceUntilIdle()
            val actual = accountsAtSync.toList()

            assertEquals(expected, actual)
        }

    @Test
    fun `the switch is on before the first sync and its result is shown after it`() =
        runTest(testDispatcher) {
            val now = Instant.fromEpochSeconds(1_800_000_000L)
            val sut = CompleteSignInHandler(
                syncSwitch = syncSwitch,
                syncRequester = FakeSyncRequester(sync = { syncStatusStore.recordSuccess(now) }),
                syncOverviewLoader = syncOverviewLoader(
                    googleAccountStore = googleAccountStore,
                    syncStatusStore = syncStatusStore,
                    now = now,
                ),
            )
            val expected = listOf(
                Message.AccessRefusedChanged(isRefused = false),
                Message.OverviewLoaded(
                    SyncOverview(
                        account = GoogleAccount("me@example.com"),
                        status = SyncStatus(lastSync = null, error = null),
                        lastSync = null,
                    ),
                ),
                Message.OverviewLoaded(
                    SyncOverview(
                        account = GoogleAccount("me@example.com"),
                        status = SyncStatus(lastSync = now, error = null),
                        lastSync = LastSync.Recent(time = now, now = now),
                    ),
                ),
            )

            with(
                scope,
            ) {
                sut.runWith(
                    Action.CompleteSignIn(Result.success(GoogleAccount("me@example.com"))),
                )
            }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }
}
