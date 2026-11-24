package by.overpas.mauth.core.db.driver

import by.overpas.mauth.core.db.OtpEntriesDatabase
import by.overpas.mauth.core.db.sync.SyncRemoval
import by.overpas.mauth.core.platform.AppDataPathProvider
import kotlinx.coroutines.test.runTest
import java.io.File
import java.sql.DriverManager
import java.util.Properties
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class DriverFactoryMigrationTest {

    private val dataDir = createTempDirectory("mauth-db-test").toFile()

    private val dbUrl = "jdbc:sqlite:${dataDir.path}/otp_entries.db"

    private val sut = DriverFactory(
        appDataPathProvider = AppDataPathProvider(
            Properties().apply {
                setProperty("os.name", "linux")
                setProperty("user.home", dataDir.path)
                setProperty("mauth.data.dir", dataDir.path)
            },
        ),
        schema = OtpEntriesDatabase.Schema,
        dbFileName = "otp_entries.db",
    )

    @Test
    fun `a file of the first version without a user version is migrated`() =
        runTest {
            DriverManager.getConnection(
                "jdbc:sqlite:${dataDir.path}/otp_entries.db",
            ).use { connection ->
                connection.createStatement().use { statement ->
                    statement.execute(FIRST_VERSION_TABLE)
                    statement.execute(FIRST_VERSION_ROW)
                }
            }
            val expected = listOf("old" to 0L)

            val actual = sut.create().use { driver ->
                OtpEntriesDatabase(driver).otpEntriesQueries
                    .getAllOtpEntries()
                    .executeAsList()
                    .map { it.id to it.updatedAt }
            }

            assertEquals(expected, actual)
        }

    @Test
    fun `a file of the first version with a user version is migrated`() =
        runTest {
            DriverManager.getConnection(
                "jdbc:sqlite:${dataDir.path}/otp_entries.db",
            ).use { connection ->
                connection.createStatement().use { statement ->
                    statement.execute(FIRST_VERSION_TABLE)
                    statement.execute(FIRST_VERSION_ROW)
                    statement.execute("PRAGMA user_version = 1")
                }
            }
            val expected = listOf("old" to 0L)

            val actual = sut.create().use { driver ->
                OtpEntriesDatabase(driver).otpEntriesQueries
                    .getAllOtpEntries()
                    .executeAsList()
                    .map { it.id to it.updatedAt }
            }

            assertEquals(expected, actual)
        }

    @Test
    fun `the removal table exists after a migration`() =
        runTest {
            DriverManager.getConnection(
                "jdbc:sqlite:${dataDir.path}/otp_entries.db",
            ).use { connection ->
                connection.createStatement().use { statement ->
                    statement.execute(FIRST_VERSION_TABLE)
                }
            }
            val expected = emptyList<SyncRemoval>()

            val actual = sut.create().use { driver ->
                OtpEntriesDatabase(driver).otpEntriesQueries
                    .getAllRemovedOtpEntries()
                    .executeAsList()
                    .map { SyncRemoval(it.id, it.removedAt) }
            }

            assertEquals(expected, actual)
        }

    @Test
    fun `a new file gets the latest schema`() =
        runTest {
            val expected = emptyList<String>()

            val actual = sut.create().use { driver ->
                OtpEntriesDatabase(driver).otpEntriesQueries
                    .getAllOtpEntries()
                    .executeAsList()
                    .map { it.id }
            }

            assertEquals(expected, actual)
        }

    @AfterTest
    fun tearDown() {
        File(dataDir.path).deleteRecursively()
    }

    private companion object {

        const val FIRST_VERSION_TABLE = "CREATE TABLE OtpEntry (id TEXT NOT NULL PRIMARY KEY, " +
            "otpType TEXT NOT NULL, name TEXT, issuer TEXT, note TEXT, secret BLOB NOT NULL, " +
            "digits INTEGER NOT NULL, hashingAlgorithm TEXT NOT NULL, counter INTEGER, " +
            "period INTEGER, usageCount INTEGER NOT NULL)"

        const val FIRST_VERSION_ROW =
            "INSERT INTO OtpEntry VALUES ('old', 'TOTP', 'n', 'i', NULL, " +
                "X'00', 6, 'SHA1', NULL, 30, 0)"
    }
}
