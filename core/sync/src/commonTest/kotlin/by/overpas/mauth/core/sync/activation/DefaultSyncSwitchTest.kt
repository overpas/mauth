package by.overpas.mauth.core.sync.activation

import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.core.sync.status.settingsSyncStatusStore
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

internal class DefaultSyncSwitchTest {

    @Test
    fun `turn on saves the account and clears an old status`() =
        runTest {
            val googleAccountStore = FakeGoogleAccountStore()
            val syncStatusStore = settingsSyncStatusStore()
            syncStatusStore.recordError(SyncError.BackupDeleted)
            val sut = DefaultSyncSwitch(
                googleAccountStore = googleAccountStore,
                googleSignIn = FakeGoogleSignIn(),
                syncStatusStore = syncStatusStore,
                workScheduler = lazyOf(FakeWorkScheduler()),
            )
            val expected = listOf("user@example.com", SyncStatus(null, null), true)

            sut.turnOn("user@example.com")
            val actual = listOf(googleAccountStore.email(), syncStatusStore.read(), sut.isOn())

            assertEquals(expected, actual)
        }

    @Test
    fun `turn off forgets the token the account and the status`() =
        runTest {
            val googleAccountStore = FakeGoogleAccountStore("user@example.com")
            val signIn = FakeGoogleSignIn()
            val syncStatusStore = settingsSyncStatusStore()
            syncStatusStore.recordSuccess(Instant.fromEpochSeconds(1L))
            val sut = DefaultSyncSwitch(
                googleAccountStore = googleAccountStore,
                googleSignIn = signIn,
                syncStatusStore = syncStatusStore,
                workScheduler = lazyOf(FakeWorkScheduler()),
            )
            val expected = listOf(null, 1, SyncStatus(null, null), false)

            sut.turnOff()
            val actual = listOf(
                googleAccountStore.email(),
                signIn.clearCount,
                syncStatusStore.read(),
                sut.isOn(),
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `turn on schedules the sync work periodically`() =
        runTest {
            val scheduler = FakeWorkScheduler()
            val sut = DefaultSyncSwitch(
                googleAccountStore = FakeGoogleAccountStore(),
                googleSignIn = FakeGoogleSignIn(),
                syncStatusStore = settingsSyncStatusStore(),
                workScheduler = lazyOf(scheduler),
            )
            val expected = listOf("by.overpas.mauth.sync")

            sut.turnOn("user@example.com")
            val actual = scheduler.scheduled

            assertEquals(expected, actual)
        }

    @Test
    fun `turn off cancels the sync work`() =
        runTest {
            val scheduler = FakeWorkScheduler()
            val sut = DefaultSyncSwitch(
                googleAccountStore = FakeGoogleAccountStore("user@example.com"),
                googleSignIn = FakeGoogleSignIn(),
                syncStatusStore = settingsSyncStatusStore(),
                workScheduler = lazyOf(scheduler),
            )
            val expected = listOf("by.overpas.mauth.sync")

            sut.turnOff()
            val actual = scheduler.cancelled

            assertEquals(expected, actual)
        }
}
