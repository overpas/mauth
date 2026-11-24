package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.feature.sync.settings.SignInFailure
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals

class GoogleDriveSyncStateMapperTest {

    @Test
    fun `no account is off with no message`() {
        val sut = SyncSettingsStore.State()
        val expected = GoogleDriveSyncState()

        val actual = sut.toGoogleDriveSyncState()

        assertEquals(expected, actual)
    }

    @Test
    fun `a refused sign in is off with the notice`() {
        val sut = SyncSettingsStore.State(signInFailure = SignInFailure.AccessNotGiven)
        val expected = GoogleDriveSyncState(notice = SyncNotice.AccessNotGiven)

        val actual = sut.toGoogleDriveSyncState()

        assertEquals(expected, actual)
    }

    @Test
    fun `a failed sign in is off with the notice`() {
        val sut = SyncSettingsStore.State(signInFailure = SignInFailure.Unknown)
        val expected = GoogleDriveSyncState(notice = SyncNotice.SignInFailed)

        val actual = sut.toGoogleDriveSyncState()

        assertEquals(expected, actual)
    }

    @Test
    fun `a deleted backup is off with the notice`() {
        val sut = SyncSettingsStore.State(
            error = SyncError.BackupDeleted,
        )
        val expected = GoogleDriveSyncState(notice = SyncNotice.BackupDeleted)

        val actual = sut.toGoogleDriveSyncState()

        assertEquals(expected, actual)
    }

    @Test
    fun `an account is on with its last sync`() {
        val sut = SyncSettingsStore.State(
            account = GoogleAccount("me@example.com"),
            lastSync = LastSync.Today(LocalTime(hour = 13, minute = 5)),
        )
        val expected = GoogleDriveSyncState(
            isOn = true,
            email = "me@example.com",
            lastSync = LastSync.Today(LocalTime(hour = 13, minute = 5)),
        )

        val actual = sut.toGoogleDriveSyncState()

        assertEquals(expected, actual)
    }

    @Test
    fun `an error of a sync is the message of an account that is on`() {
        val sut = SyncSettingsStore.State(
            account = GoogleAccount("me@example.com"),
            error = SyncError.StorageFull,
        )
        val expected = SyncErrorMessage.StorageFull

        val actual = sut.toGoogleDriveSyncState().error

        assertEquals(expected, actual)
    }

    @Test
    fun `a connection error is the connection message`() {
        val sut = SyncSettingsStore.State(
            account = GoogleAccount("me@example.com"),
            error = SyncError.NoConnection,
        )
        val expected = SyncErrorMessage.NoConnection

        val actual = sut.toGoogleDriveSyncState().error

        assertEquals(expected, actual)
    }

    @Test
    fun `an access error is the access message`() {
        val sut = SyncSettingsStore.State(
            account = GoogleAccount("me@example.com"),
            error = SyncError.NoAccess,
        )
        val expected = SyncErrorMessage.NoAccess

        val actual = sut.toGoogleDriveSyncState().error

        assertEquals(expected, actual)
    }

    @Test
    fun `a newer version error is the newer version message`() {
        val sut = SyncSettingsStore.State(
            account = GoogleAccount("me@example.com"),
            error = SyncError.NewerVersion,
        )
        val expected = SyncErrorMessage.NewerVersion

        val actual = sut.toGoogleDriveSyncState().error

        assertEquals(expected, actual)
    }

    @Test
    fun `a damaged backup error is the damaged backup message`() {
        val sut = SyncSettingsStore.State(
            account = GoogleAccount("me@example.com"),
            error = SyncError.BackupDamaged,
        )
        val expected = SyncErrorMessage.BackupDamaged

        val actual = sut.toGoogleDriveSyncState().error

        assertEquals(expected, actual)
    }

    @Test
    fun `an unknown error is the failed message`() {
        val sut = SyncSettingsStore.State(
            account = GoogleAccount("me@example.com"),
            error = SyncError.Unknown,
        )
        val expected = SyncErrorMessage.Failed

        val actual = sut.toGoogleDriveSyncState().error

        assertEquals(expected, actual)
    }

    @Test
    fun `a conflict is the failed message`() {
        val sut = SyncSettingsStore.State(
            account = GoogleAccount("me@example.com"),
            error = SyncError.Conflict,
        )
        val expected = SyncErrorMessage.Failed

        val actual = sut.toGoogleDriveSyncState().error

        assertEquals(expected, actual)
    }

    @Test
    fun `the turn off step and the sign in request are passed through`() {
        val sut = SyncSettingsStore.State(
            turnOffStep = TurnOffStep.ConfirmDeletion,
            isDeleting = true,
            isDeletionFailed = true,
            signInRequest = SignInRequest(loginHint = GoogleAccount("me@example.com")),
        )
        val expected = GoogleDriveSyncState(
            turnOffStep = TurnOffStep.ConfirmDeletion,
            isDeleting = true,
            isDeletionFailed = true,
            signInRequest = SignInRequest(loginHint = GoogleAccount("me@example.com")),
        )

        val actual = sut.toGoogleDriveSyncState()

        assertEquals(expected, actual)
    }
}
