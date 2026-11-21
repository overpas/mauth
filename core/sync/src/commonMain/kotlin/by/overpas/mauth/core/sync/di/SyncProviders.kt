package by.overpas.mauth.core.sync.di

import by.overpas.mauth.core.arch.di.IoDispatcher
import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.google.GoogleSignIn
import by.overpas.mauth.core.sync.CopyRepository
import by.overpas.mauth.core.sync.DefaultSyncCopyDeleter
import by.overpas.mauth.core.sync.DefaultSyncSwitch
import by.overpas.mauth.core.sync.SettingsSyncStatusStore
import by.overpas.mauth.core.sync.SyncCopyDeleter
import by.overpas.mauth.core.sync.SyncRun
import by.overpas.mauth.core.sync.SyncRunner
import by.overpas.mauth.core.sync.SyncStatusStore
import by.overpas.mauth.core.sync.SyncSwitch
import by.overpas.mauth.core.sync.SyncWork
import by.overpas.mauth.core.work.BackgroundWork
import by.overpas.mauth.core.work.WorkScheduler
import com.russhwolf.settings.Settings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoSet
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher

@BindingContainer
@ContributesTo(AppScope::class)
object SyncProviders {

    @Provides
    @SingleIn(AppScope::class)
    internal fun statusStore(
        settings: Lazy<Settings>,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ): SyncStatusStore =
        SettingsSyncStatusStore(settings = settings, ioDispatcher = ioDispatcher)

    @Provides
    @SingleIn(AppScope::class)
    internal fun switch(
        accountStore: GoogleAccountStore,
        signIn: GoogleSignIn,
        statusStore: SyncStatusStore,
        scheduler: Lazy<WorkScheduler>,
    ): SyncSwitch =
        DefaultSyncSwitch(
            accountStore = accountStore,
            signIn = signIn,
            statusStore = statusStore,
            scheduler = scheduler,
        )

    @Provides
    internal fun runner(syncRun: SyncRun): SyncRunner =
        syncRun

    @Provides
    @SingleIn(AppScope::class)
    internal fun copyDeleter(copies: CopyRepository): SyncCopyDeleter =
        DefaultSyncCopyDeleter(copies)

    @Provides
    @IntoSet
    @SingleIn(AppScope::class)
    internal fun work(
        accountStore: GoogleAccountStore,
        syncRun: SyncRun,
    ): BackgroundWork =
        SyncWork(accountStore = accountStore, syncRun = syncRun)
}
