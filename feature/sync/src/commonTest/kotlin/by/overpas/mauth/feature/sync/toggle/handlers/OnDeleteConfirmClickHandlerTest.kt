package by.overpas.mauth.feature.sync.toggle.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.feature.sync.FakeDriveBackupRepository
import by.overpas.mauth.feature.sync.FakeGoogleAccountStore
import by.overpas.mauth.feature.sync.FakeSyncStatusStore
import by.overpas.mauth.feature.sync.FakeSyncSwitch
import by.overpas.mauth.feature.sync.SyncSheet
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

class OnDeleteConfirmClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val googleAccountStore = FakeGoogleAccountStore(GoogleAccount("me@example.com"))
    private val syncStatusStore = FakeSyncStatusStore()
    private val syncSwitch = FakeSyncSwitch(googleAccountStore, syncStatusStore)
    private val syncOverviewLoader = syncOverviewLoader(googleAccountStore, syncStatusStore)
    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
        stateFlow = MutableStateFlow(
            State(account = GoogleAccount("me@example.com"), sheet = SyncSheet.Delete),
        ),
        context = testDispatcher,
    )

    @Test
    fun `the backup is deleted and sync turns off`() =
        runTest(testDispatcher) {
            val driveBackupRepository = FakeDriveBackupRepository()
            val sut = OnDeleteConfirmClickHandler(
                driveBackupRepository = driveBackupRepository,
                syncSwitch = syncSwitch,
                syncOverviewLoader = syncOverviewLoader,
            )
            val expected = 1 to 1

            with(scope) { sut.runWith(Intent.OnDeleteConfirmClick) }
            testScheduler.advanceUntilIdle()
            val actual = driveBackupRepository.deleteCount to syncSwitch.turnOffCount

            assertEquals(expected, actual)
        }

    @Test
    fun `the sheet closes after the backup is deleted`() =
        runTest(testDispatcher) {
            val sut = OnDeleteConfirmClickHandler(
                driveBackupRepository = FakeDriveBackupRepository(),
                syncSwitch = syncSwitch,
                syncOverviewLoader = syncOverviewLoader,
            )
            val expected = listOf(
                Message.DeletingChanged(isDeleting = true),
                Message.OverviewLoaded(
                    SyncOverview(
                        account = null,
                        status = SyncStatus(lastSync = null, error = null),
                        lastSync = null,
                    ),
                ),
                Message.SheetChanged(null),
                Message.DeletingChanged(isDeleting = false),
            )

            with(scope) { sut.runWith(Intent.OnDeleteConfirmClick) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `a failed delete keeps sync on and the sheet open with an error`() =
        runTest(testDispatcher) {
            val failure = GoogleException.NoConnection()
            val sut = OnDeleteConfirmClickHandler(
                driveBackupRepository = FakeDriveBackupRepository(Result.failure(failure)),
                syncSwitch = syncSwitch,
                syncOverviewLoader = syncOverviewLoader,
            )
            val expected = listOf(
                Message.DeletingChanged(isDeleting = true),
                Message.DeletingChanged(isDeleting = false),
                Message.DeletionFailed,
            ) to 0

            with(scope) { sut.runWith(Intent.OnDeleteConfirmClick) }
            testScheduler.advanceUntilIdle()
            val actual = scope.dispatchedMessages to syncSwitch.turnOffCount

            assertEquals(expected, actual)
        }
}
