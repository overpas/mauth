package by.overpas.mauth.main.di

import by.overpas.mauth.core.account.result.AccountResultBindings
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes
import dev.zacsweers.metro.Provides

@DependencyGraph(
    MainFlowScope::class,
    bindingContainers = [MainFlowProviders::class, AccountResultBindings::class],
)
internal interface MainFlowGraph :
    MainFlowEntryPoint,
    MainFlowGraphProviders {

    @DependencyGraph.Factory
    interface Factory {

        fun create(
            @Provides componentContext: ComponentContext,
            @Includes mainFlowDependencies: MainFlowDependencies,
        ): MainFlowGraph
    }
}
