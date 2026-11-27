package by.overpas.mauth.feature.lock.di

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.core.lock.LockSettings
import by.overpas.mauth.core.lock.ScreenLock
import com.arkivanov.mvikotlin.core.store.StoreFactory
import kotlinx.coroutines.CoroutineDispatcher

interface LockAppDependencies {

    val storeFactory: StoreFactory

    @MainDispatcher
    val mainDispatcher: CoroutineDispatcher

    @ComputationDispatcher
    val computationDispatcher: CoroutineDispatcher

    val appLock: AppLock

    val lockSettings: LockSettings

    val screenLock: ScreenLock
}
