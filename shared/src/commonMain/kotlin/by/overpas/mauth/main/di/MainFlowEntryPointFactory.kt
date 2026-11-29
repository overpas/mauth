package by.overpas.mauth.main.di

import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.createGraphFactory

@Inject
@ContributesBinding(AppScope::class)
internal class MainFlowEntryPointFactory(private val mainFlowDependencies: MainFlowDependencies) :
    MainFlowEntryPoint.Factory {

    override fun create(componentContext: ComponentContext): MainFlowEntryPoint =
        createGraphFactory<MainFlowGraph.Factory>()
            .create(
                componentContext = componentContext,
                mainFlowDependencies = mainFlowDependencies,
            )
}
