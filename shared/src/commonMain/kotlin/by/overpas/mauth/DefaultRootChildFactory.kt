package by.overpas.mauth

import by.overpas.mauth.DefaultRootComponent.Config
import by.overpas.mauth.di.RootChildBuilder
import by.overpas.mauth.di.RootGraphProviders
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.reflect.KClass

internal fun interface RootChildFactory<Config> {

    fun create(
        config: Config,
        componentContext: ComponentContext,
        rootGraphProviders: RootGraphProviders,
    ): RootComponent.Child
}

@Inject
@SingleIn(AppScope::class)
internal class DefaultRootChildFactory(
    private val childBuilders: Map<KClass<*>, RootChildBuilder>,
) : RootChildFactory<Config> {

    override fun create(
        config: Config,
        componentContext: ComponentContext,
        rootGraphProviders: RootGraphProviders,
    ): RootComponent.Child =
        childBuilders.getValue(config::class)
            .build(componentContext, rootGraphProviders)
}
