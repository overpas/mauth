package by.overpas.notes

import by.overpas.notes.DefaultRootComponent.Config
import by.overpas.notes.di.RootGraphProviders
import com.arkivanov.decompose.ComponentContext

internal fun interface RootChildBuilder<in C : Config> {

    fun build(
        config: C,
        componentContext: ComponentContext,
        rootGraphProviders: RootGraphProviders,
    ): RootComponent.Child
}
