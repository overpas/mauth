package by.overpas.mauth.di

import by.overpas.mauth.DefaultRootComponent
import by.overpas.mauth.RootChildFactory
import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.lock.AppLock
import kotlinx.coroutines.CoroutineDispatcher

internal interface RootDependencies {

    val rootChildFactory: RootChildFactory<DefaultRootComponent.Config>

    val appLock: AppLock

    val lockChildBuilder: LockChildBuilder

    @MainDispatcher
    val mainDispatcher: CoroutineDispatcher
}
