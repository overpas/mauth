package by.overpas.mauth.feature.sync.settings.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.feature.sync.FakeSync
import by.overpas.mauth.feature.sync.LastSync
import by.overpas.mauth.feature.sync.settings.GoogleDriveSyncOverview
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Action
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Intent
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Label
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import by.overpas.mauth.feature.sync.settings.googleDriveSyncOverviewLoader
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
                googleDriveSyncOverviewLoader(
                    syncOverviewReader = FakeSync(
                        account = GoogleAccount("me@example.com"),
                        status = status,
                    ),
                    now = now,
                ),
            )
            val expected = listOf(
                Message.OverviewLoaded(
                    GoogleDriveSyncOverview(
                        account = GoogleAccount("me@example.com"),
                        lastSync = LastSync.Recent(time = now - 5.minutes, now = now),
                        error = SyncError.NoConnection,
                    ),
                ),
            )

            with(scope) { sut.runWith(Intent.OnResume) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }
}
