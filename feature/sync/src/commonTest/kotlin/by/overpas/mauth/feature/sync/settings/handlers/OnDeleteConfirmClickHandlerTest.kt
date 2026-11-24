package by.overpas.mauth.feature.sync.settings.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.sync.overview.SyncOverview
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.feature.sync.FakeDriveBackupEraser
import by.overpas.mauth.feature.sync.FakeSync
import by.overpas.mauth.feature.sync.TurnOffStep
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
import kotlin.time.Instant

class OnDeleteConfirmClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val now = Instant.fromEpochSeconds(1_800_000_000L)
    private val sync = FakeSync(account = GoogleAccount("me@example.com"))
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = MutableStateFlow(
            State(
                overview = SyncOverview(
                    account = GoogleAccount("me@example.com"),
                    status = SyncStatus(lastSync = null, error = null),
                ),
                turnOffStep = TurnOffStep.ConfirmDeletion,
            ),
        ),
        context = testDispatcher,
    )

    @Test
    fun `the backup is deleted and sync turns off`() =
        runTest(testDispatcher) {
            val driveBackupEraser = FakeDriveBackupEraser()
            val sut = OnDeleteConfirmClickHandler(
                driveBackupEraser = driveBackupEraser,
                syncSwitch = sync,
                syncOverviewReader = sync,
                currentTime = { now },
            )
            val expected = 1 to 1

            with(scope) { sut.runWith(Intent.OnDeleteConfirmClick) }
            testScheduler.advanceUntilIdle()
            val actual = driveBackupEraser.deleteCount to sync.turnOffCount

            assertEquals(expected, actual)
        }

    @Test
    fun `the turn off step closes after the backup is deleted`() =
        runTest(testDispatcher) {
            val sut = OnDeleteConfirmClickHandler(
                driveBackupEraser = FakeDriveBackupEraser(),
                syncSwitch = sync,
                syncOverviewReader = sync,
                currentTime = { now },
            )
            val expected = listOf(
                Message.DeletingChanged(isDeleting = true),
                Message.OverviewLoaded(
                    overview = SyncOverview(
                        account = null,
                        status = SyncStatus(lastSync = null, error = null),
                    ),
                    readAt = now,
                ),
                Message.TurnOffStepChanged(null),
                Message.DeletingChanged(isDeleting = false),
            )

            with(scope) { sut.runWith(Intent.OnDeleteConfirmClick) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `a failed delete keeps sync on and the step open with an error`() =
        runTest(testDispatcher) {
            val failure = GoogleException.NoConnection()
            val sut = OnDeleteConfirmClickHandler(
                driveBackupEraser = FakeDriveBackupEraser(Result.failure(failure)),
                syncSwitch = sync,
                syncOverviewReader = sync,
                currentTime = { now },
            )
            val expected = listOf(
                Message.DeletingChanged(isDeleting = true),
                Message.DeletingChanged(isDeleting = false),
                Message.DeletionFailed,
            ) to 0

            with(scope) { sut.runWith(Intent.OnDeleteConfirmClick) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages to sync.turnOffCount

            assertEquals(expected, actual)
        }
}
