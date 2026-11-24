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
        )
        val readAt = Instant.fromEpochSeconds(1_800_000_000L)
        val expected = State(overview = overview, readAt = readAt)

        val actual = State().sut(Message.OverviewLoaded(overview = overview, readAt = readAt))

        assertEquals(expected, actual)
    }

    @Test
    fun `a failed sign in is kept while sync is off`() {
        val off = SyncOverview(
            account = null,
            status = SyncStatus(lastSync = null, error = null),
        )
        val expected = SignInFailure.AccessNotGiven

        val actual = State(overview = off)
            .sut(Message.SignInFailureChanged(SignInFailure.AccessNotGiven))
            .sut(Message.OverviewLoaded(overview = off, readAt = now))
            .signInFailure

        assertEquals(expected, actual)
    }

    @Test
    fun `a sign in that fails while sync is on leaves nothing when sync turns off`() {
        val on = SyncOverview(
            account = GoogleAccount("me@example.com"),
            status = SyncStatus(lastSync = null, error = SyncError.NoAccess),
        )
        val off = SyncOverview(
            account = null,
            status = SyncStatus(lastSync = null, error = null),
        )
        val expected = null

        val actual = State(overview = on)
            .sut(Message.SignInFailureChanged(SignInFailure.AccessNotGiven))
            .sut(Message.OverviewLoaded(overview = off, readAt = now))
            .signInFailure

        assertEquals(expected, actual)
    }

    @Test
    fun `a late failure before the new account is loaded leaves nothing when sync turns off`() {
        val on = SyncOverview(
            account = GoogleAccount("me@example.com"),
            status = SyncStatus(lastSync = null, error = null),
        )
        val off = SyncOverview(
            account = null,
            status = SyncStatus(lastSync = null, error = null),
        )
        val expected = null

        val actual = State(overview = off)
            .sut(Message.SignInFailureChanged(SignInFailure.Unknown))
            .sut(Message.OverviewLoaded(overview = on, readAt = now))
            .sut(Message.OverviewLoaded(overview = off, readAt = now))
            .signInFailure

        assertEquals(expected, actual)
    }

    @Test
    fun `a backup deleted in the background is the notice after a failed sign in again`() {
        val on = SyncOverview(
            account = GoogleAccount("me@example.com"),
            status = SyncStatus(lastSync = null, error = SyncError.NoAccess),
        )
        val deleted = SyncOverview(
            account = null,
            status = SyncStatus(lastSync = null, error = SyncError.BackupDeleted),
        )
        val expected = SyncNotice.BackupDeleted

        val actual = State(overview = on)
            .sut(Message.SignInFailureChanged(SignInFailure.AccessNotGiven))
            .sut(Message.OverviewLoaded(overview = deleted, readAt = now))
            .toGoogleDriveSyncState()
            .notice

        assertEquals(expected, actual)
    }
}
