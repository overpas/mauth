package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.google.account.GoogleAccountStore
import by.overpas.mauth.core.google.signin.GoogleSignIn
import by.overpas.mauth.core.sync.backup.DriveBackupEraser
import by.overpas.mauth.core.sync.status.SyncStatusStore
import by.overpas.mauth.core.sync.work.SyncRequester
import by.overpas.mauth.feature.sync.di.GoogleDriveSyncAppDependencies
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlin.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class FakeGoogleDriveSyncAppDependencies(
    override val googleSignIn: GoogleSignIn = FakeGoogleSignIn(),
    override val googleAccountStore: GoogleAccountStore = FakeGoogleAccountStore(),
    override val syncStatusStore: SyncStatusStore = FakeSyncStatusStore(),
    override val driveBackupEraser: DriveBackupEraser = FakeDriveBackupEraser(),
    override val syncRequester: SyncRequester = FakeSyncRequester(),
) : GoogleDriveSyncAppDependencies {

    override val mainDispatcher: CoroutineDispatcher = UnconfinedTestDispatcher()

    override val computationDispatcher: CoroutineDispatcher = UnconfinedTestDispatcher()

    override val storeFactory: StoreFactory = DefaultStoreFactory()

    override val syncSwitch: FakeSyncSwitch = FakeSyncSwitch(googleAccountStore, syncStatusStore)

    override val currentInstant: Instant
        get() = Instant.fromEpochSeconds(NOW_SECONDS)

    companion object {

        const val NOW_SECONDS = 1_800_000_000L
    }
}
