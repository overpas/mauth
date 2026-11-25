package by.overpas.mauth.feature.sync.settings.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.overview.SyncOverview
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.feature.sync.FakeSync
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Action
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Intent
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Label
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.time.Instant

class OnKeepBackupClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val now = Instant.fromEpochSeconds(1_800_000_000L)
    private val sync = FakeSync(account = GoogleAccount("me@example.com"), readAt = now)
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = MutableStateFlow(
            State(
                overview = SyncOverview(
                    account = GoogleAccount("me@example.com"),
                    status = SyncStatus(lastSync = null, error = null),
                    readAt = now,
                ),
            ),
        ),
        context = testDispatcher,
    )
    private val sut = OnKeepBackupClickHandler(
        syncSwitch = sync,
        syncOverviewReader = sync,
    )

    @Test
    fun `sync turns off`() =
        runTest(testDispatcher) {
            val expected = 1

            with(scope) { sut.runWith(Intent.OnKeepBackupClick) }
            testScheduler.advanceUntilIdle()
            val actual = sync.turnOffCount

            assertEquals(expected, actual)
        }

    @Test
    fun `the turn off step closes`() =
        runTest(testDispatcher) {
            val expected = Message.TurnOffStepChanged(null)

            with(scope) { sut.runWith(Intent.OnKeepBackupClick) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertContains(actual, expected)
        }

    @Test
    fun `the switch shows off`() =
        runTest(testDispatcher) {
            val expected = Message.OverviewLoaded(
                overview = SyncOverview(
                    account = null,
                    status = SyncStatus(lastSync = null, error = null),
                    readAt = now,
                ),
            )

            with(scope) { sut.runWith(Intent.OnKeepBackupClick) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertContains(actual, expected)
        }
}
