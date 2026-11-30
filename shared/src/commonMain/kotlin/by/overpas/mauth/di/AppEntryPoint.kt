package by.overpas.mauth.di

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.core.lock.AppLockRunner
import by.overpas.mauth.core.platform.PlatformApi
import by.overpas.mauth.core.work.WorkScheduler
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.CoroutineDispatcher

interface AppEntryPoint {

    val rootEntryPointFactory: RootEntryPoint.Factory

    val workScheduler: WorkScheduler

    val appLock: AppLock

    val appLockRunner: AppLockRunner

    @ComputationDispatcher
    val computationDispatcher: CoroutineDispatcher
}

fun PlatformApi.createAppEntryPoint(): AppEntryPoint =
    createGraphFactory<AppGraph.Factory>()
        .create(
            platformApi = this,
        )
