package by.overpas.mauth.core.db.driver

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import by.overpas.mauth.core.platform.AppDataPathProvider
import dev.zacsweers.metro.Inject
import java.io.File
import java.io.File.separator
import java.util.Properties

private const val FIRST_SCHEMA_VERSION = 1L

@Inject
internal actual class DriverFactory(
    private val appDataPathProvider: AppDataPathProvider,
    private val schema: SqlSchema<QueryResult.Value<Unit>>,
    private val dbFileName: String,
) {

    actual suspend fun create(): SqlDriver {
        val appDataPath = appDataPathProvider()
        File(appDataPath).mkdirs()
        val dbPath = "$appDataPath${separator}$dbFileName"
        Class.forName("org.sqlite.JDBC")
        val url = "jdbc:sqlite:$dbPath"
        if (File(dbPath).length() > 0L) {
            adoptUnversionedFile(url)
        }
        return JdbcSqliteDriver(url = url, properties = Properties(), schema = schema)
    }

    private fun adoptUnversionedFile(url: String) {
        JdbcSqliteDriver(url).use { plain ->
            val version = plain.executeQuery(
                identifier = null,
                sql = "PRAGMA user_version",
                mapper = { cursor ->
                    QueryResult.Value(if (cursor.next().value) cursor.getLong(0) else null)
                },
                parameters = 0,
            ).value
            if (version == 0L) {
                plain.execute(
                    identifier = null,
                    sql = "PRAGMA user_version = $FIRST_SCHEMA_VERSION",
                    parameters = 0,
                )
            }
        }
    }
}
