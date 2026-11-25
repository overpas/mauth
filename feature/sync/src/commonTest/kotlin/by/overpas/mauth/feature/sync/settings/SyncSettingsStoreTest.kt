package by.overpas.mauth.feature.sync.settings

import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.overview.SyncOverview
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.feature.sync.SyncNotice
import by.overpas.mauth.feature.sync.TurnOffStep
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.Message
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore.State
import by.overpas.mauth.feature.sync.toGoogleDriveSyncState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

class SyncSettingsStoreTest {

    private val now = Instant.fromEpochSeconds(1_800_000_000L)

    private val sut = SyncSettingsStore.reducer

    @Test
    fun `a failed deletion is an error of the open step`() {
        val state = State(turnOffStep = TurnOffStep.ConfirmDeletion)
        val expected = State(turnOffStep = TurnOffStep.ConfirmDeletion, isDeletionFailed = true)

        val actual = state.sut(Message.DeletionFailed)

        assertEquals(expected, actual)
    }

    @Test
    fun `another try clears the error of the deletion`() {
        val state = State(turnOffStep = TurnOffStep.ConfirmDeletion, isDeletionFailed = true)
        val expected = State(turnOffStep = TurnOffStep.ConfirmDeletion, isDeleting = true)

        val actual = state.sut(Message.DeletingChanged(isDeleting = true))

        assertEquals(expected, actual)
    }

    @Test
    fun `a closed step clears the error of the deletion`() {
        val state = State(turnOffStep = TurnOffStep.ConfirmDeletion, isDeletionFailed = true)
        val expected = State()

        val actual = state.sut(Message.TurnOffStepChanged(null))

        assertEquals(expected, actual)
    }

    @Test
    fun `a loaded overview is kept with the time of its reading`() {
        val overview = SyncOverview(
            account = GoogleAccount("me@example.com"),
            status = SyncStatus(lastSync = null, error = null),
            readAt = now,
        )
        val expected = State(overview = overview)

        val actual = State().sut(Message.OverviewLoaded(overview))

        assertEquals(expected, actual)
    }

    @Test
    fun `a failed sign in is kept while sync is off`() {
        val off = SyncOverview(
            account = null,
            status = SyncStatus(lastSync = null, error = null),
            readAt = now,
        )
        val expected = SignInFailure.AccessNotGiven

        val actual = State(overview = off)
            .sut(Message.SignInFailureChanged(SignInFailure.AccessNotGiven))
            .sut(Message.OverviewLoaded(off))
            .signInFailure

        assertEquals(expected, actual)
    }

    @Test
    fun `a failed sign in again is kept while the access is lost`() {
        val on = SyncOverview(
            account = GoogleAccount("me@example.com"),
            status = SyncStatus(lastSync = null, error = SyncError.NoAccess),
            readAt = now,
        )
        val expected = SignInFailure.AccessNotGiven

        val actual = State(overview = on)
            .sut(Message.SignInFailureChanged(SignInFailure.AccessNotGiven))
            .sut(Message.OverviewLoaded(on))
            .signInFailure

        assertEquals(expected, actual)
    }

    @Test
    fun `a failed sign in again is forgotten when the access is back`() {
        val lost = SyncOverview(
            account = GoogleAccount("me@example.com"),
            status = SyncStatus(lastSync = null, error = SyncError.NoAccess),
            readAt = now,
        )
        val synced = SyncOverview(
            account = GoogleAccount("me@example.com"),
            status = SyncStatus(lastSync = now, error = null),
            readAt = now,
        )
        val expected = null

        val actual = State(overview = lost)
            .sut(Message.SignInFailureChanged(SignInFailure.AccessNotGiven))
            .sut(Message.OverviewLoaded(synced))
            .signInFailure

        assertEquals(expected, actual)
    }

    @Test
    fun `a late failure is not kept while sync works`() {
        val on = SyncOverview(
            account = GoogleAccount("me@example.com"),
            status = SyncStatus(lastSync = now, error = null),
            readAt = now,
        )
        val expected = null

        val actual = State(overview = on)
            .sut(Message.SignInFailureChanged(SignInFailure.AccessNotGiven))
            .signInFailure

        assertEquals(expected, actual)
    }

    @Test
    fun `a sign in that fails while sync is on leaves nothing when sync turns off`() {
        val on = SyncOverview(
            account = GoogleAccount("me@example.com"),
            status = SyncStatus(lastSync = null, error = SyncError.NoAccess),
            readAt = now,
        )
        val off = SyncOverview(
            account = null,
            status = SyncStatus(lastSync = null, error = null),
            readAt = now,
        )
        val expected = null

        val actual = State(overview = on)
            .sut(Message.SignInFailureChanged(SignInFailure.AccessNotGiven))
            .sut(Message.OverviewLoaded(off))
            .signInFailure

        assertEquals(expected, actual)
    }

    @Test
    fun `a late failure before the new account is loaded leaves nothing when sync turns off`() {
        val on = SyncOverview(
            account = GoogleAccount("me@example.com"),
            status = SyncStatus(lastSync = null, error = null),
            readAt = now,
        )
        val off = SyncOverview(
            account = null,
            status = SyncStatus(lastSync = null, error = null),
            readAt = now,
        )
        val expected = null

        val actual = State(overview = off)
            .sut(Message.SignInFailureChanged(SignInFailure.Unknown))
            .sut(Message.OverviewLoaded(on))
            .sut(Message.OverviewLoaded(off))
            .signInFailure

        assertEquals(expected, actual)
    }

    @Test
    fun `a backup deleted in the background is the notice after a failed sign in again`() {
        val on = SyncOverview(
            account = GoogleAccount("me@example.com"),
            status = SyncStatus(lastSync = null, error = SyncError.NoAccess),
            readAt = now,
        )
        val deleted = SyncOverview(
            account = null,
            status = SyncStatus(lastSync = null, error = SyncError.BackupDeleted),
            readAt = now,
        )
        val expected = SyncNotice.BackupDeleted

        val actual = State(overview = on)
            .sut(Message.SignInFailureChanged(SignInFailure.AccessNotGiven))
            .sut(Message.OverviewLoaded(deleted))
            .toGoogleDriveSyncState()
            .notice

        assertEquals(expected, actual)
    }
}
