package by.overpas.mauth.core.sync.di

import by.overpas.mauth.core.sync.activation.DefaultDriveBackupEraser
import by.overpas.mauth.core.sync.activation.DefaultSyncSwitch
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.backup.DefaultDriveBackupRepository
import by.overpas.mauth.core.sync.backup.DriveBackupEraser
import by.overpas.mauth.core.sync.backup.DriveBackupRepository
import by.overpas.mauth.core.sync.overview.DefaultSyncOverviewReader
import by.overpas.mauth.core.sync.overview.SyncOverviewReader
import by.overpas.mauth.core.sync.run.SyncWork
import by.overpas.mauth.core.sync.status.SettingsSyncStatusStore
import by.overpas.mauth.core.sync.status.SyncStatusStore
import by.overpas.mauth.core.sync.work.SyncRequester
import by.overpas.mauth.core.sync.work.WorkSyncRequester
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
    internal fun overviewReader(
        defaultSyncOverviewReader: DefaultSyncOverviewReader,
    ): SyncOverviewReader =
        defaultSyncOverviewReader

    @Provides
    internal fun switch(defaultSyncSwitch: DefaultSyncSwitch): SyncSwitch =
        defaultSyncSwitch

    @Provides
    internal fun requester(workSyncRequester: WorkSyncRequester): SyncRequester =
        workSyncRequester

    @Provides
    internal fun driveBackupRepository(
        defaultDriveBackupRepository: DefaultDriveBackupRepository,
    ): DriveBackupRepository =
        defaultDriveBackupRepository

    @Provides
    internal fun driveBackupEraser(
        defaultDriveBackupEraser: DefaultDriveBackupEraser,
    ): DriveBackupEraser =
        defaultDriveBackupEraser

    @Provides
    @IntoSet
    internal fun work(syncWork: SyncWork): BackgroundWork =
        syncWork
}
