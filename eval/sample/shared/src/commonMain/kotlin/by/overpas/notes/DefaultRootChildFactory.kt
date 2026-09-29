package by.overpas.notes

import by.overpas.notes.DefaultRootComponent.Config
import by.overpas.notes.di.RootGraphProviders
import com.arkivanov.decompose.ComponentContext

internal fun interface RootChildFactory<Config> {

    fun create(
        config: Config,
        componentContext: ComponentContext,
        rootGraphProviders: RootGraphProviders,
    ): RootComponent.Child
}

internal class DefaultRootChildFactory(
    private val noteListChildBuilder: RootChildBuilder<Config.NoteList>,
    private val noteDetailChildBuilder: RootChildBuilder<Config.NoteDetail>,
) : RootChildFactory<Config> {

    override fun create(
        config: Config,
        componentContext: ComponentContext,
        rootGraphProviders: RootGraphProviders,
    ): RootComponent.Child =
        when (config) {
            is Config.NoteList -> noteListChildBuilder.build(config, componentContext, rootGraphProviders)
            is Config.NoteDetail -> noteDetailChildBuilder.build(config, componentContext, rootGraphProviders)
        }
}
