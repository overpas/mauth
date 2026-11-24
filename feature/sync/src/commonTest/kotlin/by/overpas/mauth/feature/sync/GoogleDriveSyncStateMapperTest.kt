package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore
import kotlin.test.Test
import kotlin.test.assertEquals

class GoogleDriveSyncStateMapperTest {

    @Test
    fun `no account is off with no message`() {
        val sut = SyncToggleStore.State()
        val expected = GoogleDriveSyncState()

        val actual = sut.toGoogleDriveSyncState()

        assertEquals(expected, actual)
    }

    @Test
    fun `a refused sign in is off with the notice`() {
        val sut = SyncToggleStore.State(isAccessRefused = true)
        val expected = GoogleDriveSyncState(alert = SyncAlert.AccessNotGiven)

        val actual = sut.toGoogleDriveSyncState()

        assertEquals(expected, actual)
    }

    @Test
    fun `a deleted backup is off with the notice`() {
        val sut = SyncToggleStore.State(
            status = SyncStatus(lastSync = null, error = SyncError.BackupDeleted),
        )
        val expected = GoogleDriveSyncState(alert = SyncAlert.BackupDeleted)

        val actual = sut.toGoogleDriveSyncState()

        assertEquals(expected, actual)
    }

    @Test
    fun `an account is on with its last sync`() {
        val sut = SyncToggleStore.State(
            account = GoogleAccount("me@example.com"),
            lastSync = LastSync.Today("13:05"),
        )
        val expected = GoogleDriveSyncState(
            isOn = true,
            email = "me@example.com",
            lastSync = LastSync.Today("13:05"),
        )

        val actual = sut.toGoogleDriveSyncState()

        assertEquals(expected, actual)
    }

    @Test
    fun `an error of a sync is the message of an account that is on`() {
        val sut = SyncToggleStore.State(
            account = GoogleAccount("me@example.com"),
            status = SyncStatus(lastSync = null, error = SyncError.StorageFull),
        )
        val expected = SyncAlert.StorageFull

        val actual = sut.toGoogleDriveSyncState().alert

        assertEquals(expected, actual)
    }

    @Test
    fun `a connection error is the connection alert`() {
        val sut = SyncToggleStore.State(
            account = GoogleAccount("me@example.com"),
            status = SyncStatus(lastSync = null, error = SyncError.NoConnection),
        )
        val expected = SyncAlert.NoConnection

        val actual = sut.toGoogleDriveSyncState().alert

        assertEquals(expected, actual)
    }

    @Test
    fun `an access error is the access alert`() {
        val sut = SyncToggleStore.State(
            account = GoogleAccount("me@example.com"),
            status = SyncStatus(lastSync = null, error = SyncError.NoAccess),
        )
        val expected = SyncAlert.NoAccess

        val actual = sut.toGoogleDriveSyncState().alert

        assertEquals(expected, actual)
    }

    @Test
    fun `a newer version error is the newer version alert`() {
        val sut = SyncToggleStore.State(
            account = GoogleAccount("me@example.com"),
            status = SyncStatus(lastSync = null, error = SyncError.NewerVersion),
        )
        val expected = SyncAlert.NewerVersion

        val actual = sut.toGoogleDriveSyncState().alert

        assertEquals(expected, actual)
    }

    @Test
    fun `an unknown error is the failed alert`() {
        val sut = SyncToggleStore.State(
            account = GoogleAccount("me@example.com"),
            status = SyncStatus(lastSync = null, error = SyncError.Unknown),
        )
        val expected = SyncAlert.Failed

        val actual = sut.toGoogleDriveSyncState().alert

        assertEquals(expected, actual)
    }

    @Test
    fun `a conflict is the failed alert`() {
        val sut = SyncToggleStore.State(
            account = GoogleAccount("me@example.com"),
            status = SyncStatus(lastSync = null, error = SyncError.Conflict),
        )
        val expected = SyncAlert.Failed

        val actual = sut.toGoogleDriveSyncState().alert

        assertEquals(expected, actual)
    }

    @Test
    fun `the sheet and the sign in request are passed through`() {
        val sut = SyncToggleStore.State(
            sheet = SyncSheet.Delete,
            isDeleting = true,
            isDeletionFailed = true,
            signInRequest = SignInRequest(loginHint = GoogleAccount("me@example.com")),
        )
        val expected = GoogleDriveSyncState(
            sheet = SyncSheet.Delete,
            isDeleting = true,
            isDeletionFailed = true,
            signInRequest = SignInRequest(loginHint = GoogleAccount("me@example.com")),
        )

        val actual = sut.toGoogleDriveSyncState()

        assertEquals(expected, actual)
    }
}
