package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.feature.sync.FakeGoogleAccountStore
import by.overpas.mauth.feature.sync.FakeSyncStatusStore
import by.overpas.mauth.feature.sync.LastSync
import by.overpas.mauth.feature.sync.toggle.SyncOverview
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Action
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Intent
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Label
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.State
import by.overpas.mauth.feature.sync.toggle.syncOverviewLoader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class OnResumeHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val now = Instant.fromEpochSeconds(1_800_000_000L)
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = MutableStateFlow(State()),
        context = testDispatcher,
    )

    @Test
    fun `the account and the status are read`() =
        runTest(testDispatcher) {
            val status = SyncStatus(lastSync = now - 5.minutes, error = SyncError.NoConnection)
            val sut = OnResumeHandler(
                syncOverviewLoader(
                    googleAccountStore = FakeGoogleAccountStore(GoogleAccount("me@example.com")),
                    syncStatusStore = FakeSyncStatusStore(status),
                    now = now,
                ),
            )
            val expected = listOf(
                Message.OverviewLoaded(
                    SyncOverview(
                        account = GoogleAccount("me@example.com"),
                        status = status,
                        lastSync = LastSync.Recent(time = now - 5.minutes, now = now),
                    ),
                ),
            )

            with(scope) { sut.runWith(Intent.OnResume) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }
}
