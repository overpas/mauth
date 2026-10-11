package by.overpas.mauth.core.db.di

import app.cash.sqldelight.db.SqlDriver
import by.overpas.mauth.core.db.DriverFactory
import by.overpas.mauth.core.db.OtpEntriesDatabase
import by.overpas.mauth.core.db.OtpEntriesQueries
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

internal class OtpEntriesQueriesProvider(
    private val driverFactory: DriverFactory,
    private val ioDispatcher: CoroutineDispatcher,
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
