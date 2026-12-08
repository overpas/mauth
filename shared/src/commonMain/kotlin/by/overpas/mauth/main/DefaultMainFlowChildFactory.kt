package by.overpas.mauth.main

import by.overpas.mauth.main.MainFlowNavigationStore.Config
import by.overpas.mauth.main.di.MainFlowChildBuilder
import by.overpas.mauth.main.di.MainFlowGraphProviders
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.reflect.KClass

internal fun interface MainFlowChildFactory<Config> {

    fun create(
        config: Config,
        componentContext: ComponentContext,
        mainFlowGraphProviders: MainFlowGraphProviders,
    ): MainFlowComponent.Child
}

@Inject
@SingleIn(AppScope::class)
internal class DefaultMainFlowChildFactory(
    private val childBuilders: Map<KClass<*>, MainFlowChildBuilder>,
) : MainFlowChildFactory<Config> {

    override fun create(
        config: Config,
        componentContext: ComponentContext,
        mainFlowGraphProviders: MainFlowGraphProviders,
    ): MainFlowComponent.Child =
        childBuilders.getValue(config::class)
            .build(
                config = config,
                componentContext = componentContext,
                mainFlowGraphProviders = mainFlowGraphProviders,
            )
}
