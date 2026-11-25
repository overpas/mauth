package by.overpas.mauth

import by.overpas.mauth.di.AppEntryPoint
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.backhandler.BackHandler
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.statekeeper.StateKeeper

fun AppEntryPoint.createRootComponent(
    lifecycle: Lifecycle,
    stateKeeper: StateKeeper,
    backHandler: BackHandler,
): RootComponent {
    val componentContext = DefaultComponentContext(
        lifecycle = lifecycle,
        stateKeeper = stateKeeper,
        backHandler = backHandler,
    )
    return rootEntryPointFactory.create(componentContext).rootComponent
}
