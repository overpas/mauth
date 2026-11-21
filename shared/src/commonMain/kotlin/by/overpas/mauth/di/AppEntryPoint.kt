package by.overpas.mauth.di

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.platform.PlatformApi
import by.overpas.mauth.core.work.WorkScheduler
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.coroutines.withLifecycle
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

interface AppEntryPoint {

    val rootEntryPointFactory: RootEntryPoint.Factory

    val workScheduler: WorkScheduler

    @MainDispatcher
    val mainDispatcher: CoroutineDispatcher
}

fun PlatformApi.createAppEntryPoint(): AppEntryPoint =
    createGraphFactory<AppGraph.Factory>()
        .create(
            platformApi = this,
        )

fun AppEntryPoint.startWork(lifecycle: Lifecycle) {
    CoroutineScope(mainDispatcher)
        .withLifecycle(lifecycle)
        .launch { workScheduler.start(lifecycle) }
}
