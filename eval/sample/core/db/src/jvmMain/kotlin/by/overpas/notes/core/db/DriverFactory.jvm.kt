package by.overpas.notes.core.db

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import dev.zacsweers.metro.Inject
import java.util.Properties

@Inject
internal actual class DriverFactory(private val schema: SqlSchema<QueryResult.Value<Unit>>) {

    actual fun create(): SqlDriver =
        JdbcSqliteDriver(
            url = JdbcSqliteDriver.IN_MEMORY,
            properties = Properties(),
            schema = schema,
        )
}
