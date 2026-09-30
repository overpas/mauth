package by.overpas.notes

import by.overpas.notes.DefaultRootComponent.Config
import by.overpas.notes.di.RootGraphProviders
import com.arkivanov.decompose.ComponentContext

internal fun interface RootChildBuilder {

    fun build(
        config: Config,
        componentContext: ComponentContext,
        rootGraphProviders: RootGraphProviders,
    ): RootComponent.Child
}
