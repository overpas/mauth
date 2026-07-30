package by.overpass.mauth.core.db

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import by.overpass.mauth.core.otp.HashingAlgorithm
import by.overpass.mauth.core.otp.OtpInfo
import by.overpass.mauth.core.otp.TotpConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.io.File
import java.util.Properties
import kotlin.test.AfterTest
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.Uuid

class SqliteOtpDbTest {

    private val testDbFileName = "test.db"
    private val sqlDriver = JdbcSqliteDriver(
        url = "jdbc:sqlite:$testDbFileName",
        properties = Properties(),
        schema = OtpEntriesDatabase.Schema,
    )
    private val queries = OtpEntriesQueries(sqlDriver)
    private val mapper = OtpEntryMapper()

    private val db = SqliteOtpDb(
        otpEntriesQueries = queries,
        mapper = mapper,
        ioDispatcher = Dispatchers.IO,
        computationDispatcher = Dispatchers.Default,
    )

    @Test
    fun testObserveAllOtpEmpty() = runTest {
        val expected = listOf<OtpInfo>()

        val actual = db.all().first()

        assertEquals(expected, actual)
    }

    @Test
    fun testGetAllOtpEmpty() = runTest {
        val expected = listOf<OtpInfo>()

        val actual = db.getAll()

        assertEquals(expected, actual)
    }

    @Test
    fun testOtpInserted() = runTest {
        val codeEntry = OtpInfo(
            id = Uuid.random().toHexString(),
            config = TotpConfig(
                hashingAlgorithm = HashingAlgorithm.SHA1,
                digits = 6,
                key = byteArrayOf(0),
                period = 30.seconds,
            ),
            name = "test",
            issuer = "test",
            note = "test",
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
