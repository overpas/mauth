package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.google.signin.GoogleSignIn
import by.overpas.mauth.core.lock.LockSettings
import by.overpas.mauth.core.lock.ScreenLock
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.backup.DriveBackupEraser
import by.overpas.mauth.core.sync.overview.SyncOverviewReader
import by.overpas.mauth.core.sync.work.SyncRequester
import by.overpas.mauth.feature.sync.di.GoogleDriveSyncAppDependencies
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher

@OptIn(ExperimentalCoroutinesApi::class)
class FakeGoogleDriveSyncAppDependencies(
    override val googleSignIn: GoogleSignIn = FakeGoogleSignIn(),
    override val lockSettings: LockSettings = FakeLockSettings(),
    sync: FakeSync = FakeSync(),
    override val driveBackupEraser: DriveBackupEraser = FakeDriveBackupEraser(sync),
    override val syncRequester: SyncRequester = FakeSyncRequester(),
) : GoogleDriveSyncAppDependencies {

    override val mainDispatcher: CoroutineDispatcher = UnconfinedTestDispatcher()

    override val computationDispatcher: CoroutineDispatcher = UnconfinedTestDispatcher()

    override val storeFactory: StoreFactory = DefaultStoreFactory()

    override val screenLock: ScreenLock = FakeScreenLock()

    override val syncSwitch: SyncSwitch = sync

    override val syncOverviewReader: SyncOverviewReader = sync
}
