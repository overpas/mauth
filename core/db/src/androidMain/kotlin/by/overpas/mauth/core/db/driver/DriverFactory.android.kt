package by.overpas.mauth.core.db.driver

import android.content.Context
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import by.overpas.mauth.core.db.key.DbKeyStore
import dev.zacsweers.metro.Inject
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

private const val SQLCIPHER_LIBRARY = "sqlcipher"

@Inject
internal actual class DriverFactory(
    private val context: Context,
    private val dbKeyStore: DbKeyStore,
    private val schema: SqlSchema<QueryResult.Value<Unit>>,
    private val dbFileName: String,
) {

    actual suspend fun create(): SqlDriver {
        System.loadLibrary(SQLCIPHER_LIBRARY)
        val passphrase = dbKeyStore
            .loadOrCreate { context.deleteDatabase(dbFileName) }
            .encodeToByteArray()
        return AndroidSqliteDriver(
            schema = schema,
            context = context,
            name = dbFileName,
            factory = SupportOpenHelperFactory(passphrase),
        )
    }
}
