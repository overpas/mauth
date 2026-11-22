package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.db.SyncSnapshot
import by.overpas.mauth.core.sync.activation.FakeGoogleAccountStore
import by.overpas.mauth.core.sync.backup.DefaultDriveBackupRepository
import by.overpas.mauth.core.sync.backup.DriveBackupMapper
import by.overpas.mauth.core.sync.backup.FakeDriveApi
import by.overpas.mauth.core.sync.backup.TestJsonCodec
import by.overpas.mauth.core.sync.merge.SyncMerge
import by.overpas.mauth.core.sync.status.settingsSyncStatusStore
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant

internal class SyncWorkTest {

    @Test
    fun `the work is enabled while an account is signed in`() =
        runTest {
            val accountStore = FakeGoogleAccountStore("user@example.com")
            val status = settingsSyncStatusStore()
            val sut = SyncWork(
                accountStore = accountStore,
                syncRun = SyncRun(
                    attempt = SyncAttempt(
                        otpSync = FakeOtpSyncDb(SyncSnapshot(emptyList(), emptyList())),
                        backups = DefaultDriveBackupRepository(
                            drive = FakeDriveApi(),
                            codec = TestJsonCodec(),
                            mapper = DriveBackupMapper(),
                        ),
                        planner = SyncScenarioPlanner(SyncMerge()),
                        statusStore = status,
                    ),
                    failures = SyncFailureHandler(
                        statusStore = status,
                        syncSwitch = FakeSyncSwitch(isTurnedOn = false),
                    ),
                    statusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = false),
                    currentTime = { Instant.fromEpochSeconds(1L) },
                ),
            )
            val isEnabled = sut.isEnabled()

            assertTrue(isEnabled)
        }

    @Test
    fun `the work is not enabled with no account`() =
        runTest {
            val status = settingsSyncStatusStore()
            val sut = SyncWork(
                accountStore = FakeGoogleAccountStore(),
                syncRun = SyncRun(
                    attempt = SyncAttempt(
                        otpSync = FakeOtpSyncDb(SyncSnapshot(emptyList(), emptyList())),
                        backups = DefaultDriveBackupRepository(
                            drive = FakeDriveApi(),
                            codec = TestJsonCodec(),
                            mapper = DriveBackupMapper(),
                        ),
                        planner = SyncScenarioPlanner(SyncMerge()),
                        statusStore = status,
                    ),
                    failures = SyncFailureHandler(
                        statusStore = status,
                        syncSwitch = FakeSyncSwitch(isTurnedOn = false),
                    ),
                    statusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = false),
                    currentTime = { Instant.fromEpochSeconds(1L) },
                ),
            )
            val isEnabled = sut.isEnabled()

            assertFalse(isEnabled)
        }
}
