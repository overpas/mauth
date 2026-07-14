package by.overpass.mauth.core.db

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.File
import java.util.Properties
import kotlin.test.AfterTest
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class SqliteOtpEntriesDbTest {

    private val testDbFileName = "test.db"
    private val sqlDriver = JdbcSqliteDriver(
        url = "jdbc:sqlite:$testDbFileName",
        properties = Properties(),
        schema = OtpEntriesDatabase.Schema,
    )
    private val queries = OtpEntriesQueries(sqlDriver)

    private val db = SqliteOtpEntriesDb(queries)

    @Test
    fun testObserveAllOtpEntriesEmpty() = runTest {
        val expected = listOf<OtpEntryModel>()

        val actual = db.all().first()

        assertEquals(expected, actual)
    }

    @Test
    fun testGetAllOtpEntriesEmpty() = runTest {
        val expected = listOf<OtpEntryModel>()

        val actual = db.getAll()

        assertEquals(expected, actual)
    }

    @Test
    fun testOtpEntriesInserted() = runTest {
        val codeEntry = OtpEntryModel(
            id = Uuid.random().toHexString(),
            otpType = "TOTP",
            name = "test",
            issuer = "test",
            note = "test",
            secret = byteArrayOf(0),
            digits = 6,
            hashingAlgorithm = "SHA1",
            counter = 0,
            period = 30,
            pin = null,
            usageCount = 0,
        )

        db.insert(codeEntry)
        val actual = db.getAll()

        assertContentEquals(listOf(codeEntry), actual)
    }

    @AfterTest
    fun tearDown() {
        File(testDbFileName)
            .takeIf(File::exists)
            ?.delete()
    }
}
