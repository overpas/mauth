package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.db.SyncSnapshot
import by.overpas.mauth.core.sync.activation.FakeGoogleAccountStore
import by.overpas.mauth.core.sync.backup.DefaultDriveBackupRepository
import by.overpas.mauth.core.sync.backup.DriveBackupCodec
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
            val googleAccountStore = FakeGoogleAccountStore("user@example.com")
            val status = settingsSyncStatusStore()
            val sut = SyncWork(
                googleAccountStore = googleAccountStore,
                syncRunner = SyncRun(
                    syncAttempt = SyncAttempt(
                        otpSyncDb = FakeOtpSyncDb(SyncSnapshot(emptyList(), emptyList())),
                        driveBackupRepository = DefaultDriveBackupRepository(
                            driveApi = FakeDriveApi(),
                            driveBackupCodec = DriveBackupCodec(
                                jsonCodec = TestJsonCodec(),
                                driveBackupMapper = DriveBackupMapper(),
                            ),
                        ),
                        syncScenarioPlanner = SyncScenarioPlanner(SyncMerge()),
                        syncStatusStore = status,
                    ),
                    syncFailureHandler = SyncFailureHandler(
                        syncStatusStore = status,
                        syncSwitch = FakeSyncSwitch(isTurnedOn = false),
                    ),
                    syncStatusStore = status,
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
                googleAccountStore = FakeGoogleAccountStore(),
                syncRunner = SyncRun(
                    syncAttempt = SyncAttempt(
                        otpSyncDb = FakeOtpSyncDb(SyncSnapshot(emptyList(), emptyList())),
                        driveBackupRepository = DefaultDriveBackupRepository(
                            driveApi = FakeDriveApi(),
                            driveBackupCodec = DriveBackupCodec(
                                jsonCodec = TestJsonCodec(),
                                driveBackupMapper = DriveBackupMapper(),
                            ),
                        ),
                        syncScenarioPlanner = SyncScenarioPlanner(SyncMerge()),
                        syncStatusStore = status,
                    ),
                    syncFailureHandler = SyncFailureHandler(
                        syncStatusStore = status,
                        syncSwitch = FakeSyncSwitch(isTurnedOn = false),
                    ),
                    syncStatusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = false),
                    currentTime = { Instant.fromEpochSeconds(1L) },
                ),
            )
            val isEnabled = sut.isEnabled()

            assertFalse(isEnabled)
        }
}
