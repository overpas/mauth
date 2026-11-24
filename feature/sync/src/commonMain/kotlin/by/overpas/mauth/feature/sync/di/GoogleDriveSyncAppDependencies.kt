package by.overpas.mauth.feature.sync.di

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.google.account.GoogleAccountStore
import by.overpas.mauth.core.google.signin.GoogleSignIn
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.backup.DriveBackupEraser
import by.overpas.mauth.core.sync.status.SyncStatusStore
import by.overpas.mauth.core.sync.work.SyncRequester
import com.arkivanov.mvikotlin.core.store.StoreFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlin.time.Instant

interface GoogleDriveSyncAppDependencies {

    val storeFactory: StoreFactory

    @MainDispatcher
    val mainDispatcher: CoroutineDispatcher

    @ComputationDispatcher
    val computationDispatcher: CoroutineDispatcher

    val googleSignIn: GoogleSignIn

    val googleAccountStore: GoogleAccountStore

    val syncStatusStore: SyncStatusStore

    val syncSwitch: SyncSwitch

    val syncRequester: SyncRequester

    val driveBackupEraser: DriveBackupEraser

    val currentInstant: Instant
}
