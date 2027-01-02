package by.overpas.mauth.core.db.driver

import app.cash.sqldelight.db.use
import by.overpas.mauth.core.db.OtpEntriesDatabase
import by.overpas.mauth.core.db.key.DbKeyStore
import co.touchlab.sqliter.DatabaseFileContext
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.test.runTest
import platform.posix.fclose
import platform.posix.fopen
import platform.posix.fputs
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

private const val DB_FILE_NAME = "missing_key_test.db"

internal class DriverFactoryMissingKeyTest {

    private val sut = DriverFactory(
        dbKeyStore = DbKeyStore(EmptySecureStorage()),
        schema = OtpEntriesDatabase.Schema,
        dbFileName = DB_FILE_NAME,
    )

    @OptIn(ExperimentalForeignApi::class)
    @Test
    fun `a database whose key is missing is replaced with an empty one`() =
        runTest {
            val file = fopen(DatabaseFileContext.databasePath(DB_FILE_NAME, null), "w")
            fputs("not a database ".repeat(1000), file)
            fclose(file)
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
        DatabaseFileContext.deleteDatabase(DB_FILE_NAME)
    }
}
