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
            val accountStore = FakeGoogleAccountStore()
            val statusStore = settingsSyncStatusStore()
            statusStore.recordError(SyncError.BackupDeleted)
            val sut = DefaultSyncSwitch(
                accountStore = accountStore,
                signIn = FakeGoogleSignIn(),
                statusStore = statusStore,
                scheduler = lazyOf(FakeWorkScheduler()),
            )
            val expected = listOf("user@example.com", SyncStatus(null, null), true)

            sut.turnOn("user@example.com")
            val actual = listOf(accountStore.email(), statusStore.read(), sut.isOn())

            assertEquals(expected, actual)
        }

    @Test
    fun `turn off forgets the token the account and the status`() =
        runTest {
            val accountStore = FakeGoogleAccountStore("user@example.com")
            val signIn = FakeGoogleSignIn()
            val statusStore = settingsSyncStatusStore()
            statusStore.recordSuccess(Instant.fromEpochSeconds(1L))
            val sut = DefaultSyncSwitch(
                accountStore = accountStore,
                signIn = signIn,
                statusStore = statusStore,
                scheduler = lazyOf(FakeWorkScheduler()),
            )
            val expected = listOf(null, 1, SyncStatus(null, null), false)

            sut.turnOff()
            val actual = listOf(
                accountStore.email(),
                signIn.clearCount,
                statusStore.read(),
                sut.isOn(),
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `turn on schedules the sync work periodically`() =
        runTest {
            val scheduler = FakeWorkScheduler()
            val sut = DefaultSyncSwitch(
                accountStore = FakeGoogleAccountStore(),
                signIn = FakeGoogleSignIn(),
                statusStore = settingsSyncStatusStore(),
                scheduler = lazyOf(scheduler),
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
                accountStore = FakeGoogleAccountStore("user@example.com"),
                signIn = FakeGoogleSignIn(),
                statusStore = settingsSyncStatusStore(),
                scheduler = lazyOf(scheduler),
            )
            val expected = listOf("by.overpas.mauth.sync")

            sut.turnOff()
            val actual = scheduler.cancelled

            assertEquals(expected, actual)
        }
}
