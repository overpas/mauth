package by.overpas.mauth.di

import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.core.lock.AppLockRunner
import by.overpas.mauth.core.platform.PlatformApi
import by.overpas.mauth.core.work.WorkScheduler
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

interface AppEntryPoint {

    val rootEntryPointFactory: RootEntryPoint.Factory

    val workScheduler: WorkScheduler

    val appLock: AppLock

    val appLockRunner: AppLockRunner

    @ComputationDispatcher
    val computationDispatcher: CoroutineDispatcher
}

fun PlatformApi.createAppEntryPoint(
    ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
): AppEntryPoint =
    createGraphFactory<AppGraph.Factory>()
        .create(
            platformApi = this,
            ioDispatcher = ioDispatcher,
        )
