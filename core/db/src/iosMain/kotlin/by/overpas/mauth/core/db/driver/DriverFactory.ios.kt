package by.overpas.mauth.core.db.driver

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import by.overpas.mauth.core.db.key.DbKeyStore
import co.touchlab.sqliter.DatabaseConfiguration
import co.touchlab.sqliter.DatabaseFileContext
import dev.zacsweers.metro.Inject

@Inject
internal actual class DriverFactory(
    private val dbKeyStore: DbKeyStore,
    private val schema: SqlSchema<QueryResult.Value<Unit>>,
    private val dbFileName: String,
) {

    actual suspend fun create(): SqlDriver {
        val key = dbKeyStore.loadOrCreate { DatabaseFileContext.deleteDatabase(dbFileName) }
        return NativeSqliteDriver(
            schema = schema,
            name = dbFileName,
            onConfiguration = { configuration ->
                configuration.copy(encryptionConfig = DatabaseConfiguration.Encryption(key = key))
            },
        )
    }
}
