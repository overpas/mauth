package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.overview.SyncOverview
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.feature.sync.settings.SignInFailure
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class GoogleDriveSyncStateMapperTest {

    private val now = Instant.fromEpochSeconds(1_800_000_000L)

    @Test
    fun `no account is off with no problem`() {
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
    fun `a failed sign in again is on with the notice and the access problem`() {
        val sut = SyncSettingsStore.State(
            overview = SyncOverview(
                account = GoogleAccount("me@example.com"),
                status = SyncStatus(lastSync = null, error = SyncError.NoAccess),
                readAt = now,
            ),
            signInFailure = SignInFailure.AccessNotGiven,
        )
        val expected = GoogleDriveSyncState(
            isOn = true,
            email = "me@example.com",
            notice = SyncNotice.AccessNotGiven,
            problem = SyncProblem.NoAccess,
        )

        val actual = sut.toGoogleDriveSyncState()

        assertEquals(expected, actual)
    }

    @Test
    fun `a deleted backup is off with the notice`() {
        val sut = SyncSettingsStore.State(
            overview = SyncOverview(
                account = null,
                status = SyncStatus(lastSync = null, error = SyncError.BackupDeleted),
                readAt = now,
            ),
        )
        val expected = GoogleDriveSyncState(notice = SyncNotice.BackupDeleted)

        val actual = sut.toGoogleDriveSyncState()

        assertEquals(expected, actual)
    }

    @Test
    fun `an account is on with its last sync`() {
        val sut = SyncSettingsStore.State(
            overview = SyncOverview(
                account = GoogleAccount("me@example.com"),
                status = SyncStatus(lastSync = now - 5.minutes, error = null),
                readAt = now,
            ),
        )
        val expected = GoogleDriveSyncState(
            isOn = true,
            email = "me@example.com",
            lastSync = LastSync.Recent(time = now - 5.minutes, now = now),
        )

        val actual = sut.toGoogleDriveSyncState()

        assertEquals(expected, actual)
    }

    @Test
    fun `an error of a sync is the problem of an account that is on`() {
        val sut = SyncSettingsStore.State(
            overview = SyncOverview(
                account = GoogleAccount("me@example.com"),
                status = SyncStatus(lastSync = null, error = SyncError.StorageFull),
                readAt = now,
            ),
        )
        val expected = SyncProblem.StorageFull

        val actual = sut.toGoogleDriveSyncState().problem

        assertEquals(expected, actual)
    }

    @Test
    fun `a connection error is the connection problem`() {
        val sut = SyncSettingsStore.State(
            overview = SyncOverview(
                account = GoogleAccount("me@example.com"),
                status = SyncStatus(lastSync = null, error = SyncError.NoConnection),
                readAt = now,
            ),
        )
        val expected = SyncProblem.NoConnection

        val actual = sut.toGoogleDriveSyncState().problem

        assertEquals(expected, actual)
    }

    @Test
    fun `an access error is the access problem`() {
        val sut = SyncSettingsStore.State(
            overview = SyncOverview(
                account = GoogleAccount("me@example.com"),
                status = SyncStatus(lastSync = null, error = SyncError.NoAccess),
                readAt = now,
            ),
        )
        val expected = SyncProblem.NoAccess

        val actual = sut.toGoogleDriveSyncState().problem

        assertEquals(expected, actual)
    }

    @Test
    fun `a newer version error is the newer version problem`() {
        val sut = SyncSettingsStore.State(
            overview = SyncOverview(
                account = GoogleAccount("me@example.com"),
                status = SyncStatus(lastSync = null, error = SyncError.NewerVersion),
                readAt = now,
            ),
        )
        val expected = SyncProblem.NewerVersion

        val actual = sut.toGoogleDriveSyncState().problem

        assertEquals(expected, actual)
    }

    @Test
    fun `a damaged backup error is the damaged backup problem`() {
        val sut = SyncSettingsStore.State(
            overview = SyncOverview(
                account = GoogleAccount("me@example.com"),
                status = SyncStatus(lastSync = null, error = SyncError.BackupDamaged),
                readAt = now,
            ),
        )
        val expected = SyncProblem.BackupDamaged

        val actual = sut.toGoogleDriveSyncState().problem

        assertEquals(expected, actual)
    }

    @Test
    fun `an unknown error is the failed problem`() {
        val sut = SyncSettingsStore.State(
            overview = SyncOverview(
                account = GoogleAccount("me@example.com"),
                status = SyncStatus(lastSync = null, error = SyncError.Unknown),
                readAt = now,
            ),
        )
        val expected = SyncProblem.Failed

        val actual = sut.toGoogleDriveSyncState().problem

        assertEquals(expected, actual)
    }

    @Test
    fun `a conflict is the failed problem`() {
        val sut = SyncSettingsStore.State(
            overview = SyncOverview(
                account = GoogleAccount("me@example.com"),
                status = SyncStatus(lastSync = null, error = SyncError.Conflict),
                readAt = now,
            ),
        )
        val expected = SyncProblem.Failed

        val actual = sut.toGoogleDriveSyncState().problem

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
