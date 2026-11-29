package by.overpas.mauth.di

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.main.di.MainFlowEntryPoint
import kotlinx.coroutines.CoroutineDispatcher

internal interface RootDependencies {

    val mainFlowEntryPointFactory: MainFlowEntryPoint.Factory

    val appLock: AppLock

    val lockChildBuilder: LockChildBuilder

    @MainDispatcher
    val mainDispatcher: CoroutineDispatcher
}
