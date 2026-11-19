package by.overpas.mauth.core.sync

import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.work.BackgroundWork
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoSet
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private const val WORK_ID = "by.overpas.mauth.sync"

@Inject
@ContributesIntoSet(AppScope::class)
internal class SyncWork(
    accountStore: GoogleAccountStore,
    private val syncRun: SyncRun,
) : BackgroundWork {

    override val id: String = WORK_ID

    override val enabled: Flow<Boolean> = accountStore.email.map { email -> email != null }

    override suspend fun run(): Result<Unit> =
        syncRun.run()
}
