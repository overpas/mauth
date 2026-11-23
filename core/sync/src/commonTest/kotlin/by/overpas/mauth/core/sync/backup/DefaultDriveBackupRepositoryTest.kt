package by.overpas.mauth.core.sync.backup

import by.overpas.mauth.core.google.DriveFile
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class DefaultDriveBackupRepositoryTest {

    private val oldest = DriveFile(id = "oldest", version = "1")
    private val newest = DriveFile(id = "newest", version = "1")
    private val emptyBackup = """{"formatVersion":1,"accounts":[],"removed":[]}"""
    private val driveBackupCodec = DriveBackupCodec(
        jsonCodec = TestJsonCodec(),
        driveBackupMapper = DriveBackupMapper(),
    )

    @Test
    fun `find reads the oldest copy when Drive has two`() =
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
    fun `delete removes every copy`() =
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
}
