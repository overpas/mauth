package by.overpas.mauth.core.db.di

import app.cash.sqldelight.db.SqlDriver
import by.overpas.mauth.core.arch.di.IoDispatcher
import by.overpas.mauth.core.db.OtpEntriesDatabase
import by.overpas.mauth.core.db.OtpEntriesQueries
import by.overpas.mauth.core.db.driver.DriverFactory
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Inject
@SingleIn(AppScope::class)
internal class OtpEntriesQueriesProvider(
    private val driverFactory: DriverFactory,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {

    private val mutex = Mutex()
    private val queries = CompletableDeferred<OtpEntriesQueries>()

    suspend fun get(): OtpEntriesQueries =
        mutex.withLock {
            if (!queries.isCompleted) {
                queries.complete(OtpEntriesDatabase(driver()).otpEntriesQueries)
            }
            queries.await()
        }

    private suspend fun driver(): SqlDriver =
        withContext(ioDispatcher) { driverFactory.create() }
}
