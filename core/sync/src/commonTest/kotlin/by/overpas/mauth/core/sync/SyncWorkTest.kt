package by.overpas.mauth.core.sync

import by.overpas.mauth.core.db.SyncSnapshot
import com.russhwolf.settings.MapSettings
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant

internal class SyncWorkTest {

    @Test
    fun `the work is on while an account is signed in`() =
        runTest {
            val accountStore = FakeGoogleAccountStore("user@example.com")
            val status = SettingsSyncStatusStore(MapSettings())
            val sut = SyncWork(
                accountStore = accountStore,
                syncRun = SyncRun(
                    attempt = SyncAttempt(
                        otpSync = FakeOtpSyncDb(SyncSnapshot(emptyList(), emptyList())),
                        copies = CopyRepository(
                            drive = FakeDriveClient(),
                            codec = TestJsonCodec(),
                            mapper = CopyMapper(),
                        ),
                        merge = SyncMerge(),
                        statusStore = status,
                    ),
                    failures = SyncFailureHandler(
                        statusStore = status,
                        syncSwitch = FakeSyncSwitch(isOn = false),
                    ),
                    statusStore = status,
                    syncSwitch = FakeSyncSwitch(isOn = false),
                    currentTime = { Instant.fromEpochSeconds(1L) },
                ),
            )
            val isEnabled = sut.enabled.first()

            assertTrue(isEnabled)
        }

    @Test
    fun `the work is off with no account`() =
        runTest {
            val status = SettingsSyncStatusStore(MapSettings())
            val sut = SyncWork(
                accountStore = FakeGoogleAccountStore(),
                syncRun = SyncRun(
                    attempt = SyncAttempt(
                        otpSync = FakeOtpSyncDb(SyncSnapshot(emptyList(), emptyList())),
                        copies = CopyRepository(
                            drive = FakeDriveClient(),
                            codec = TestJsonCodec(),
                            mapper = CopyMapper(),
                        ),
                        merge = SyncMerge(),
                        statusStore = status,
                    ),
                    failures = SyncFailureHandler(
                        statusStore = status,
                        syncSwitch = FakeSyncSwitch(isOn = false),
                    ),
                    statusStore = status,
                    syncSwitch = FakeSyncSwitch(isOn = false),
                    currentTime = { Instant.fromEpochSeconds(1L) },
                ),
            )
            val isEnabled = sut.enabled.first()

            assertFalse(isEnabled)
        }
}
