package by.overpas.mauth

import by.overpas.mauth.DefaultRootComponent.Config
import by.overpas.mauth.di.RootChildBuilder
import by.overpas.mauth.di.RootGraphProviders
import com.arkivanov.decompose.ComponentContext
import kotlin.reflect.KClass

internal fun interface RootChildFactory<Config> {

    fun createChild(
        config: Config,
        componentContext: ComponentContext,
        rootGraphProviders: RootGraphProviders,
    ): RootComponent.Child
}

internal class DefaultRootChildFactory(
    private val childBuilders: Map<KClass<*>, RootChildBuilder>,
) : RootChildFactory<Config> {

    override fun createChild(
        config: Config,
        componentContext: ComponentContext,
        rootGraphProviders: RootGraphProviders,
    ): RootComponent.Child =
        childBuilders.getValue(config::class)
            .build(componentContext, rootGraphProviders)
}
