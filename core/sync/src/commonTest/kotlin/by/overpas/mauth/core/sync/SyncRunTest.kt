package by.overpas.mauth.core.sync

import by.overpas.mauth.core.db.OtpSyncDb
import by.overpas.mauth.core.db.SyncChanges
import by.overpas.mauth.core.db.SyncEntry
import by.overpas.mauth.core.db.SyncSnapshot
import by.overpas.mauth.core.google.DriveFile
import by.overpas.mauth.core.google.GoogleException
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

internal class SyncRunTest {

    private val now = Instant.fromEpochSeconds(2_000L)
    private val before = Instant.fromEpochSeconds(1_000L)
    private val file = DriveFile(id = "file", version = "1")
    private val saved = DriveFile(id = "file", version = "2")
    private val local = SyncEntry(
        info = OtpInfo(
            id = "local",
            name = "local",
            issuer = "issuer",
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                secret = Secret(byteArrayOf(1)),
                period = 30.seconds,
            ),
        ),
        updatedAt = 3L,
    )
    private val snapshot = SyncSnapshot(entries = listOf(local), removals = emptyList())
    private val emptyCopy = """{"formatVersion":1,"accounts":[],"removed":[]}"""
    private val remoteCopy =
        """{"formatVersion":1,"accounts":[{"id":"remote","issuer":"issuer",""" +
            """"name":"remote","secret":"AAAQE","type":"TOTP","algorithm":"SHA1","digits":6,""" +
            """"period":30,"updatedAt":5}],"removed":[]}"""
    private val noConnection = GoogleException.NoConnection()
    private val noAccess = GoogleException.NoAccess()
    private val storageFull = GoogleException.StorageFull()

    @Test
    fun `no copy and never synced creates the copy with the accounts of the device`() =
        runTest {
            val drive = FakeDriveApi(
                finds = listOf(Result.success(null)),
                saves = listOf(Result.success(file)),
                versions = listOf(Result.success(file)),
            )
            val status = settingsSyncStatusStore()
            val sut = SyncRun(
                attempt = SyncAttempt(
                    otpSync = FakeOtpSyncDb(snapshot),
                    copies = CopyRepository(
                        drive = drive,
                        codec = TestJsonCodec(),
                        mapper = CopyMapper(),
                    ),
                    merge = SyncMerge(),
                    statusStore = status,
                ),
                failures = SyncFailureHandler(
                    statusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                ),
                statusStore = status,
                syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                currentTime = { now },
            )
            val expected = listOf(1, true, now)

            sut.run()
            val actual = listOf(
                drive.created.size,
                """"id":"local"""" in drive.created.single(),
                status.status.first().lastSync,
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `two runs at the same time create one copy`() =
        runTest {
            val gate = CompletableDeferred<Unit>()
            val drive = FakeDriveApi(
                finds = listOf(Result.success(null)),
                saves = listOf(Result.success(file)),
                versions = listOf(Result.success(file)),
            )
            val status = settingsSyncStatusStore()
            val syncSwitch = FakeSyncSwitch(isTurnedOn = true)
            val sut = SyncRun(
                attempt = SyncAttempt(
                    otpSync = object : OtpSyncDb {
                        override suspend fun snapshot(): SyncSnapshot {
                            gate.await()
                            return snapshot
                        }

                        override suspend fun apply(changes: SyncChanges) =
                            Unit
                    },
                    copies = CopyRepository(
                        drive = drive,
                        codec = TestJsonCodec(),
                        mapper = CopyMapper(),
                    ),
                    merge = SyncMerge(),
                    statusStore = status,
                ),
                failures = SyncFailureHandler(statusStore = status, syncSwitch = syncSwitch),
                statusStore = status,
                syncSwitch = syncSwitch,
                currentTime = { now },
            )
            val expected = listOf(1, 0, null)

            val runs = List(2) { launch(start = CoroutineStart.UNDISPATCHED) { sut.run() } }
            gate.complete(Unit)
            runs.joinAll()
            val actual = listOf(drive.created.size, drive.updated.size, status.status.first().error)

            assertEquals(expected, actual)
        }

    @Test
    fun `an empty device makes an empty copy`() =
        runTest {
            val drive = FakeDriveApi(
                finds = listOf(Result.success(null)),
                saves = listOf(Result.success(file)),
                versions = listOf(Result.success(file)),
            )
            val status = settingsSyncStatusStore()
            val sut = SyncRun(
                attempt = SyncAttempt(
                    otpSync = FakeOtpSyncDb(SyncSnapshot(emptyList(), emptyList())),
                    copies = CopyRepository(
                        drive = drive,
                        codec = TestJsonCodec(),
                        mapper = CopyMapper(),
                    ),
                    merge = SyncMerge(),
                    statusStore = status,
                ),
                failures = SyncFailureHandler(
                    statusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                ),
                statusStore = status,
                syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                currentTime = { now },
            )
            val expected = listOf(emptyCopy)

            sut.run()
            val actual = drive.created

            assertEquals(expected, actual)
        }

    @Test
    fun `a copy that is gone after a sync turns sync off`() =
        runTest {
            val status = settingsSyncStatusStore()
            status.recordSuccess(before)
            val syncSwitch = FakeSyncSwitch(isTurnedOn = true)
            val otpSync = FakeOtpSyncDb(snapshot)
            val sut = SyncRun(
                attempt = SyncAttempt(
                    otpSync = otpSync,
                    copies = CopyRepository(
                        drive = FakeDriveApi(finds = listOf(Result.success(null))),
                        codec = TestJsonCodec(),
                        mapper = CopyMapper(),
                    ),
                    merge = SyncMerge(),
                    statusStore = status,
                ),
                failures = SyncFailureHandler(statusStore = status, syncSwitch = syncSwitch),
                statusStore = status,
                syncSwitch = syncSwitch,
                currentTime = { now },
            )
            val expected = listOf(1, SyncError.CopyDeleted, emptyList<SyncChanges>())

            sut.run()
            val actual = listOf(
                syncSwitch.turnOffCount,
                status.status.first().error,
                otpSync.applied,
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `a copy of a newer version stops the sync`() =
        runTest {
            val status = settingsSyncStatusStore()
            val otpSync = FakeOtpSyncDb(snapshot)
            val drive = FakeDriveApi(
                finds = listOf(Result.success(file)),
                downloads = listOf(Result.success("""{"formatVersion":2,"accounts":[]}""")),
            )
            val sut = SyncRun(
                attempt = SyncAttempt(
                    otpSync = otpSync,
                    copies = CopyRepository(
                        drive = drive,
                        codec = TestJsonCodec(),
                        mapper = CopyMapper(),
                    ),
                    merge = SyncMerge(),
                    statusStore = status,
                ),
                failures = SyncFailureHandler(
                    statusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                ),
                statusStore = status,
                syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                currentTime = { now },
            )
            val expected = listOf<Any?>(SyncError.NewerVersion, null, 0)

            sut.run()
            val actual = listOf(
                status.status.first().error,
                status.status.first().lastSync,
                otpSync.applied.size + drive.updated.size,
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `no connection keeps the last good sync time`() =
        runTest {
            val status = settingsSyncStatusStore()
            status.recordSuccess(before)
            val sut = SyncRun(
                attempt = SyncAttempt(
                    otpSync = FakeOtpSyncDb(snapshot),
                    copies = CopyRepository(
                        drive = FakeDriveApi(finds = listOf(Result.failure(noConnection))),
                        codec = TestJsonCodec(),
                        mapper = CopyMapper(),
                    ),
                    merge = SyncMerge(),
                    statusStore = status,
                ),
                failures = SyncFailureHandler(
                    statusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                ),
                statusStore = status,
                syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                currentTime = { now },
            )
            val expected = SyncStatus(lastSync = before, error = SyncError.NoConnection)

            sut.run()
            val actual = status.status.first()

            assertEquals(expected, actual)
        }

    @Test
    fun `no access stores the access error`() =
        runTest {
            val status = settingsSyncStatusStore()
            val sut = SyncRun(
                attempt = SyncAttempt(
                    otpSync = FakeOtpSyncDb(snapshot),
                    copies = CopyRepository(
                        drive = FakeDriveApi(finds = listOf(Result.failure(noAccess))),
                        codec = TestJsonCodec(),
                        mapper = CopyMapper(),
                    ),
                    merge = SyncMerge(),
                    statusStore = status,
                ),
                failures = SyncFailureHandler(
                    statusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                ),
                statusStore = status,
                syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                currentTime = { now },
            )
            val expected = SyncError.NoAccess

            sut.run()
            val actual = status.status.first().error

            assertEquals(expected, actual)
        }

    @Test
    fun `a full storage stores the storage error`() =
        runTest {
            val status = settingsSyncStatusStore()
            val drive = FakeDriveApi(
                finds = listOf(Result.success(file)),
                downloads = listOf(Result.success(emptyCopy)),
                saves = listOf(Result.failure(storageFull)),
            )
            val sut = SyncRun(
                attempt = SyncAttempt(
                    otpSync = FakeOtpSyncDb(snapshot),
                    copies = CopyRepository(
                        drive = drive,
                        codec = TestJsonCodec(),
                        mapper = CopyMapper(),
                    ),
                    merge = SyncMerge(),
                    statusStore = status,
                ),
                failures = SyncFailureHandler(
                    statusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                ),
                statusStore = status,
                syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                currentTime = { now },
            )
            val expected = SyncError.StorageFull

            sut.run()
            val actual = status.status.first().error

            assertEquals(expected, actual)
        }

    @Test
    fun `a failed upload leaves the accounts of the device unchanged`() =
        runTest {
            val otpSync = FakeOtpSyncDb(snapshot)
            val status = settingsSyncStatusStore()
            val drive = FakeDriveApi(
                finds = listOf(Result.success(file)),
                downloads = listOf(Result.success(remoteCopy)),
                saves = listOf(Result.failure(noConnection)),
            )
            val sut = SyncRun(
                attempt = SyncAttempt(
                    otpSync = otpSync,
                    copies = CopyRepository(
                        drive = drive,
                        codec = TestJsonCodec(),
                        mapper = CopyMapper(),
                    ),
                    merge = SyncMerge(),
                    statusStore = status,
                ),
                failures = SyncFailureHandler(
                    statusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                ),
                statusStore = status,
                syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                currentTime = { now },
            )
            val expected = emptyList<SyncChanges>()

            sut.run()
            val actual = otpSync.applied

            assertEquals(expected, actual)
        }

    @Test
    fun `accounts of the copy are applied to the device after the upload`() =
        runTest {
            val otpSync = FakeOtpSyncDb(snapshot)
            val status = settingsSyncStatusStore()
            val drive = FakeDriveApi(
                finds = listOf(Result.success(file)),
                downloads = listOf(Result.success(remoteCopy)),
                saves = listOf(Result.success(saved)),
                versions = listOf(Result.success(saved)),
            )
            val sut = SyncRun(
                attempt = SyncAttempt(
                    otpSync = otpSync,
                    copies = CopyRepository(
                        drive = drive,
                        codec = TestJsonCodec(),
                        mapper = CopyMapper(),
                    ),
                    merge = SyncMerge(),
                    statusStore = status,
                ),
                failures = SyncFailureHandler(
                    statusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                ),
                statusStore = status,
                syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                currentTime = { now },
            )
            val expected = listOf(listOf("remote"), 1)

            sut.run()
            val actual = listOf(
                otpSync.applied.single().upsert.map { it.info.id },
                drive.updated.size,
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `a copy with nothing new is not uploaded`() =
        runTest {
            val otpSync = FakeOtpSyncDb(SyncSnapshot(emptyList(), emptyList()))
            val status = settingsSyncStatusStore()
            val drive = FakeDriveApi(
                finds = listOf(Result.success(file)),
                downloads = listOf(Result.success(emptyCopy)),
            )
            val sut = SyncRun(
                attempt = SyncAttempt(
                    otpSync = otpSync,
                    copies = CopyRepository(
                        drive = drive,
                        codec = TestJsonCodec(),
                        mapper = CopyMapper(),
                    ),
                    merge = SyncMerge(),
                    statusStore = status,
                ),
                failures = SyncFailureHandler(
                    statusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                ),
                statusStore = status,
                syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                currentTime = { now },
            )
            val expected = listOf(0, now)

            sut.run()
            val actual = listOf(drive.updated.size, status.status.first().lastSync)

            assertEquals(expected, actual)
        }

    @Test
    fun `another writer after the upload makes the run merge again`() =
        runTest {
            val status = settingsSyncStatusStore()
            val newer = DriveFile(id = "file", version = "3")
            val drive = FakeDriveApi(
                finds = listOf(Result.success(file), Result.success(newer)),
                downloads = listOf(Result.success(emptyCopy), Result.success(emptyCopy)),
                saves = listOf(Result.success(saved), Result.success(saved)),
                versions = listOf(Result.success(newer), Result.success(saved)),
            )
            val sut = SyncRun(
                attempt = SyncAttempt(
                    otpSync = FakeOtpSyncDb(snapshot),
                    copies = CopyRepository(
                        drive = drive,
                        codec = TestJsonCodec(),
                        mapper = CopyMapper(),
                    ),
                    merge = SyncMerge(),
                    statusStore = status,
                ),
                failures = SyncFailureHandler(
                    statusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                ),
                statusStore = status,
                syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                currentTime = { now },
            )
            val expected = listOf(2, now)

            sut.run()
            val actual = listOf(drive.downloadCount, status.status.first().lastSync)

            assertEquals(expected, actual)
        }

    @Test
    fun `the run merges at most three times`() =
        runTest {
            val status = settingsSyncStatusStore()
            val newer = DriveFile(id = "file", version = "9")
            val drive = FakeDriveApi(
                finds = List(3) { Result.success(file) },
                downloads = List(3) { Result.success(emptyCopy) },
                saves = List(3) { Result.success(saved) },
                versions = List(3) { Result.success(newer) },
            )
            val sut = SyncRun(
                attempt = SyncAttempt(
                    otpSync = FakeOtpSyncDb(snapshot),
                    copies = CopyRepository(
                        drive = drive,
                        codec = TestJsonCodec(),
                        mapper = CopyMapper(),
                    ),
                    merge = SyncMerge(),
                    statusStore = status,
                ),
                failures = SyncFailureHandler(
                    statusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                ),
                statusStore = status,
                syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                currentTime = { now },
            )
            val expected = listOf(3, now)

            sut.run()
            val actual = listOf(drive.downloadCount, status.status.first().lastSync)

            assertEquals(expected, actual)
        }

    @Test
    fun `a run with no signed in account does nothing`() =
        runTest {
            val status = settingsSyncStatusStore()
            val drive = FakeDriveApi()
            val sut = SyncRun(
                attempt = SyncAttempt(
                    otpSync = FakeOtpSyncDb(snapshot),
                    copies = CopyRepository(
                        drive = drive,
                        codec = TestJsonCodec(),
                        mapper = CopyMapper(),
                    ),
                    merge = SyncMerge(),
                    statusStore = status,
                ),
                failures = SyncFailureHandler(
                    statusStore = status,
                    syncSwitch = FakeSyncSwitch(isTurnedOn = false),
                ),
                statusStore = status,
                syncSwitch = FakeSyncSwitch(isTurnedOn = false),
                currentTime = { now },
            )
            val expected = SyncStatus(lastSync = null, error = null)

            sut.run()
            val actual = status.status.first()

            assertEquals(expected, actual)
        }
}
