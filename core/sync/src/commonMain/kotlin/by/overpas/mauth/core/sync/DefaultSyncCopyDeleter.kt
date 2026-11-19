package by.overpas.mauth.core.sync

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@Inject
@ContributesBinding(AppScope::class)
internal class DefaultSyncCopyDeleter(private val copies: CopyRepository) : SyncCopyDeleter {

    override suspend fun delete(): Result<Unit> =
        copies.delete()
}
