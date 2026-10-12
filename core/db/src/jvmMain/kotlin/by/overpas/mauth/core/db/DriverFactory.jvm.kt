package by.overpas.mauth.core.db

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import by.overpas.mauth.core.arch.di.IoDispatcher
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File
import java.io.File.separator

@Inject
internal actual class DriverFactory(
    private val appDataPathProvider: AppDataPathProvider,
    private val schema: SqlSchema<QueryResult.Value<Unit>>,
    private val dbFileName: String,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {

    actual suspend fun create(): SqlDriver {
        val appDataPath = appDataPathProvider()
        File(appDataPath).mkdirs()
        val dbPath = "$appDataPath${separator}$dbFileName"
        val dbFile = File(dbPath)
        Class.forName("org.sqlite.JDBC")
        val driver = JdbcSqliteDriver("jdbc:sqlite:$dbPath")
        if (!dbFile.exists()) {
            withContext(ioDispatcher) {
                dbFile.createNewFile()
            }
            schema.create(driver)
        }
        return driver
    }
}
