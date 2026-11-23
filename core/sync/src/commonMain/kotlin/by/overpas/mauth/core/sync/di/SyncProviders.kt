package by.overpas.mauth.core.sync.di

import by.overpas.mauth.core.sync.activation.DefaultSyncSwitch
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.backup.DefaultDriveBackupRepository
import by.overpas.mauth.core.sync.backup.DriveBackupRepository
import by.overpas.mauth.core.sync.backup.SyncDriveBackupRepository
import by.overpas.mauth.core.sync.run.ScheduledSyncRunner
import by.overpas.mauth.core.sync.run.SyncRun
import by.overpas.mauth.core.sync.run.SyncRunner
import by.overpas.mauth.core.sync.status.SettingsSyncStatusStore
import by.overpas.mauth.core.sync.status.SyncStatusStore
import by.overpas.mauth.core.work.BackgroundWork
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.IntoSet
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object SyncProviders {

    @Provides
    internal fun statusStore(settingsSyncStatusStore: SettingsSyncStatusStore): SyncStatusStore =
        settingsSyncStatusStore

    @Provides
    internal fun switch(defaultSyncSwitch: DefaultSyncSwitch): SyncSwitch =
        defaultSyncSwitch

    @Provides
    internal fun runner(scheduledSyncRunner: ScheduledSyncRunner): SyncRunner =
        scheduledSyncRunner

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
    internal fun work(syncRun: SyncRun): BackgroundWork =
        syncRun
}
