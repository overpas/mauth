package by.overpas.mauth.core.sync

import kotlinx.coroutines.flow.first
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
            statusStore.recordError(SyncError.CopyDeleted)
            val sut = DefaultSyncSwitch(
                accountStore = accountStore,
                signIn = FakeGoogleSignIn(),
                statusStore = statusStore,
            )
            val expected = listOf("user@example.com", SyncStatus(null, null), true)

            sut.turnOn("user@example.com")
            val actual = listOf(accountStore.email.first(), statusStore.status.first(), sut.isOn())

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
            )
            val expected = listOf(null, 1, SyncStatus(null, null), false)

            sut.turnOff()
            val actual = listOf(
                accountStore.email.first(),
                signIn.clearCount,
                statusStore.status.first(),
                sut.isOn(),
            )

            assertEquals(expected, actual)
        }
}
