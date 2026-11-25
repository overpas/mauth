package by.overpas.mauth.core.sync.backup

import by.overpas.mauth.core.db.sync.SyncSnapshot
import by.overpas.mauth.core.google.drive.DriveFile
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.error.toSyncError
import by.overpas.mauth.core.test.TestJsonCodec
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class DefaultDriveBackupRepositoryTest {

    private val oldest = DriveFile(id = "oldest", revision = "1")
    private val newest = DriveFile(id = "newest", revision = "1")
    private val emptyBackup = """{"formatVersion":1,"accounts":[],"removed":[]}"""
    private val driveBackupCodec = DriveBackupCodec(
        jsonCodec = TestJsonCodec(),
        driveBackupMapper = DriveBackupMapper(),
    )
    private val notFound = GoogleException.NotFound()
    private val unknown = GoogleException.Unknown()

    @Test
    fun `find reads the oldest backup when Drive has two`() =
        runTest {
            val driveApi = FakeDriveApi(
                finds = listOf(Result.success(listOf(oldest, newest))),
                downloads = listOf(Result.success(emptyBackup)),
            )
            val sut = DefaultDriveBackupRepository(
                driveApi = driveApi,
                driveBackupCodec = driveBackupCodec,
            )

            val actual = sut.find().getOrNull()?.file

            assertEquals(oldest, actual)
        }

    @Test
    fun `a backup that disappears before the download is no backup`() =
        runTest {
            val sut = DefaultDriveBackupRepository(
                driveApi = FakeDriveApi(
                    finds = listOf(Result.success(listOf(oldest))),
                    downloads = listOf(Result.failure(notFound)),
                ),
                driveBackupCodec = driveBackupCodec,
            )
            val expected = Result.success(null)

            val actual = sut.find()

            assertEquals(expected, actual)
        }

    @Test
    fun `a folder that is not found is a failure`() =
        runTest {
            val sut = DefaultDriveBackupRepository(
                driveApi = FakeDriveApi(finds = listOf(Result.failure(notFound))),
                driveBackupCodec = driveBackupCodec,
            )

            val actual = sut.find().exceptionOrNull()

            assertIs<GoogleException.NotFound>(actual)
        }

    @Test
    fun `a backup that is already gone is deleted`() =
        runTest {
            val sut = DefaultDriveBackupRepository(
                driveApi = FakeDriveApi(
                    finds = listOf(Result.success(listOf(oldest))),
                    deletions = listOf(Result.failure(notFound)),
                ),
                driveBackupCodec = driveBackupCodec,
            )
            val expected = Result.success(Unit)

            val actual = sut.delete()

            assertEquals(expected, actual)
        }

    @Test
    fun `a backup that cannot be deleted is a failure`() =
        runTest {
            val sut = DefaultDriveBackupRepository(
                driveApi = FakeDriveApi(
                    finds = listOf(Result.success(listOf(oldest))),
                    deletions = listOf(Result.failure(unknown)),
                ),
                driveBackupCodec = driveBackupCodec,
            )

            val actual = sut.delete().exceptionOrNull()

            assertIs<GoogleException.Unknown>(actual)
        }

    @Test
    fun `a damaged backup can be deleted`() =
        runTest {
            val driveApi = FakeDriveApi(
                finds = List(2) { Result.success(listOf(oldest)) },
                downloads = listOf(Result.success("{not json")),
            )
            val sut = DefaultDriveBackupRepository(
                driveApi = driveApi,
                driveBackupCodec = driveBackupCodec,
            )
            val expected = listOf(SyncError.BackupDamaged, Result.success(Unit), listOf("oldest"))

            val error = sut.find().exceptionOrNull()?.toSyncError()
            val deletion = sut.delete()
            val actual = listOf(error, deletion, driveApi.deleted)

            assertEquals(expected, actual)
        }

    @Test
    fun `delete removes every backup`() =
        runTest {
            val driveApi = FakeDriveApi(finds = listOf(Result.success(listOf(oldest, newest))))
            val sut = DefaultDriveBackupRepository(
                driveApi = driveApi,
                driveBackupCodec = driveBackupCodec,
            )
            val expected = listOf("oldest", "newest")

            sut.delete()
            val actual = driveApi.deleted

            assertEquals(expected, actual)
        }

    @Test
    fun `a backup that another device created first replaces the new one`() =
        runTest {
            val driveApi = FakeDriveApi(
                finds = listOf(Result.success(listOf(oldest, newest))),
                saves = listOf(Result.success(newest)),
            )
            val sut = DefaultDriveBackupRepository(
                driveApi = driveApi,
                driveBackupCodec = driveBackupCodec,
            )
            val expected = Result.success(SaveOutcome.ChangedElsewhere) to listOf("newest")

            val result = sut.save(
                file = null,
                snapshot = SyncSnapshot(entries = emptyList(), removals = emptyList()),
            )
            val actual = result to driveApi.deleted

            assertEquals(expected, actual)
        }

    @Test
    fun `a new backup that is the oldest one stays`() =
        runTest {
            val driveApi = FakeDriveApi(
                finds = listOf(Result.success(listOf(oldest, newest))),
                saves = listOf(Result.success(oldest)),
                revisions = listOf(Result.success(oldest)),
            )
            val sut = DefaultDriveBackupRepository(
                driveApi = driveApi,
                driveBackupCodec = driveBackupCodec,
            )
            val expected = Result.success(SaveOutcome.Saved) to emptyList<String>()

            val result = sut.save(
                file = null,
                snapshot = SyncSnapshot(entries = emptyList(), removals = emptyList()),
            )
            val actual = result to driveApi.deleted

            assertEquals(expected, actual)
        }
}
