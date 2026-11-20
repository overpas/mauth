package by.overpas.mauth.feature.sync.di

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.google.GoogleSignIn
import by.overpas.mauth.core.sync.SyncCopyDeleter
import by.overpas.mauth.core.sync.SyncRunner
import by.overpas.mauth.core.sync.SyncStatusStore
import by.overpas.mauth.core.sync.SyncSwitch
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

    val syncRunner: SyncRunner

    val syncCopyDeleter: SyncCopyDeleter

    val currentInstant: Instant
}
