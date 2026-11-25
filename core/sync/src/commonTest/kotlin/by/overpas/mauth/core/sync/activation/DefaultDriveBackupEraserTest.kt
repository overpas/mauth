package by.overpas.mauth.core.sync.activation

import by.overpas.mauth.core.google.drive.DriveFile
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.sync.backup.DefaultDriveBackupRepository
import by.overpas.mauth.core.sync.backup.DriveBackupCodec
import by.overpas.mauth.core.sync.backup.DriveBackupMapper
import by.overpas.mauth.core.sync.backup.FakeDriveApi
import by.overpas.mauth.core.sync.run.FakeSyncSwitch
import by.overpas.mauth.core.test.TestJsonCodec
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultDriveBackupEraserTest {

    private val file = DriveFile(id = "file", revision = "1")
    private val driveBackupCodec = DriveBackupCodec(
        jsonCodec = TestJsonCodec(),
        driveBackupMapper = DriveBackupMapper(),
    )
    private val noConnection = GoogleException.NoConnection()

    @Test
    fun `the backup is deleted and sync turns off`() =
        runTest {
            val driveApi = FakeDriveApi(finds = listOf(Result.success(listOf(file))))
            val syncSwitch = FakeSyncSwitch(isTurnedOn = true)
            val sut = DefaultDriveBackupEraser(
                driveBackupRepository = DefaultDriveBackupRepository(
                    driveApi = driveApi,
                    driveBackupCodec = driveBackupCodec,
                ),
                syncSwitch = syncSwitch,
                syncLock = SyncLock(),
            )
            val expected = listOf("file") to listOf(null)

            sut.deleteAndTurnOff()
            val actual = driveApi.deleted to syncSwitch.turnOffReasons

            assertEquals<Any>(expected, actual)
        }

    @Test
    fun `a failed deletion turns nothing off`() =
        runTest {
            val syncSwitch = FakeSyncSwitch(isTurnedOn = true)
            val sut = DefaultDriveBackupEraser(
                driveBackupRepository = DefaultDriveBackupRepository(
                    driveApi = FakeDriveApi(finds = listOf(Result.failure(noConnection))),
                    driveBackupCodec = driveBackupCodec,
                ),
                syncSwitch = syncSwitch,
                syncLock = SyncLock(),
            )
            val expected = true to 0

            val result = sut.deleteAndTurnOff()
            val actual = result.isFailure to syncSwitch.turnOffReasons.size

            assertEquals(expected, actual)
        }

    @Test
    fun `the deletion waits for the run in progress and removes its upload`() =
        runTest {
            val gate = CompletableDeferred<Unit>()
            val driveApi = FakeDriveApi(saves = listOf(Result.success(file)))
            val syncLock = SyncLock()
            val sut = DefaultDriveBackupEraser(
                driveBackupRepository = DefaultDriveBackupRepository(
                    driveApi = driveApi,
                    driveBackupCodec = driveBackupCodec,
                ),
                syncSwitch = FakeSyncSwitch(isTurnedOn = true),
                syncLock = syncLock,
            )
            val expected = listOf("file")

            val run = launch(start = CoroutineStart.UNDISPATCHED) {
                syncLock.withLock {
                    gate.await()
                    driveApi.create(name = "mauth-sync.json", content = "")
                }
            }
            val deletion = launch(start = CoroutineStart.UNDISPATCHED) { sut.deleteAndTurnOff() }
            gate.complete(Unit)
            joinAll(run, deletion)
            val actual = driveApi.deleted

            assertEquals(expected, actual)
        }
}
