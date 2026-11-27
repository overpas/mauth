package by.overpas.mauth.feature.sync.di

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.google.signin.GoogleSignIn
import by.overpas.mauth.core.lock.AppLockSwitch
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.backup.DriveBackupEraser
import by.overpas.mauth.core.sync.overview.SyncOverviewReader
import by.overpas.mauth.core.sync.work.SyncRequester
import com.arkivanov.mvikotlin.core.store.StoreFactory
import kotlinx.coroutines.CoroutineDispatcher

interface GoogleDriveSyncAppDependencies {

    val storeFactory: StoreFactory

    @MainDispatcher
    val mainDispatcher: CoroutineDispatcher

    @ComputationDispatcher
    val computationDispatcher: CoroutineDispatcher

    val googleSignIn: GoogleSignIn

    val appLockSwitch: AppLockSwitch

    val syncSwitch: SyncSwitch

    val syncOverviewReader: SyncOverviewReader

    val syncRequester: SyncRequester

    val driveBackupEraser: DriveBackupEraser
}
