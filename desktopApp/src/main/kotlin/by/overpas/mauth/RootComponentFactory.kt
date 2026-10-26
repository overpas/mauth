package by.overpas.mauth

import by.overpas.mauth.core.platform.PlatformApi
import by.overpas.mauth.di.createAppEntryPoint
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle

fun PlatformApi.createRootComponent(lifecycle: Lifecycle): RootComponent {
    val componentContext = DefaultComponentContext(
        lifecycle = lifecycle,
        stateKeeper = stateSaver,
    )
    return createAppEntryPoint().rootEntryPointFactory.create(componentContext).rootComponent
}
