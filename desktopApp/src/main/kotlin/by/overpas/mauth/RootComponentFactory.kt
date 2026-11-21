package by.overpas.mauth

import by.overpas.mauth.core.platform.PlatformApi
import by.overpas.mauth.di.createAppEntryPoint
import by.overpas.mauth.di.startWork
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.backhandler.BackHandler
import com.arkivanov.essenty.lifecycle.Lifecycle

fun PlatformApi.createRootComponent(
    lifecycle: Lifecycle,
    backHandler: BackHandler,
): RootComponent {
    val componentContext = DefaultComponentContext(
        lifecycle = lifecycle,
        stateKeeper = stateSaver,
        backHandler = backHandler,
    )
    val appEntryPoint = createAppEntryPoint()
    appEntryPoint.startWork(lifecycle)
    return appEntryPoint.rootEntryPointFactory.create(componentContext).rootComponent
}
