package by.overpas.mauth.core.sync.di

import by.overpas.mauth.core.arch.di.IoDispatcher
import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.google.GoogleSignIn
import by.overpas.mauth.core.sync.activation.DefaultSyncSwitch
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.backup.DefaultDriveBackupRepository
import by.overpas.mauth.core.sync.backup.DriveBackupRepository
import by.overpas.mauth.core.sync.backup.SyncDriveBackupRepository
import by.overpas.mauth.core.sync.run.SyncRun
import by.overpas.mauth.core.sync.run.SyncRunner
import by.overpas.mauth.core.sync.run.SyncWork
import by.overpas.mauth.core.sync.status.SettingsSyncStatusStore
import by.overpas.mauth.core.sync.status.SyncStatusStore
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
        googleAccountStore: GoogleAccountStore,
        signIn: GoogleSignIn,
        syncStatusStore: SyncStatusStore,
        scheduler: Lazy<WorkScheduler>,
    ): SyncSwitch =
        DefaultSyncSwitch(
            googleAccountStore = googleAccountStore,
            signIn = signIn,
            syncStatusStore = syncStatusStore,
            scheduler = scheduler,
        )

    @Provides
    internal fun runner(syncRun: SyncRun): SyncRunner =
        syncRun

    @Provides
    internal fun internalDriveBackupRepository(
        driveBackupRepository: DefaultDriveBackupRepository,
    ): SyncDriveBackupRepository =
        driveBackupRepository

    @Provides
    internal fun driveBackupRepository(
        driveBackupRepository: SyncDriveBackupRepository,
    ): DriveBackupRepository =
        driveBackupRepository

    @Provides
    @IntoSet
    @SingleIn(AppScope::class)
    internal fun work(
        googleAccountStore: GoogleAccountStore,
        syncRunner: SyncRunner,
    ): BackgroundWork =
        SyncWork(googleAccountStore = googleAccountStore, syncRunner = syncRunner)
}
