package by.overpas.mauth.main.di

import by.overpas.mauth.feature.export.di.ExportAppDependencies
import by.overpas.mauth.feature.export.di.ExportGraph
import by.overpas.mauth.main.MainFlowComponent
import by.overpas.mauth.main.MainFlowNavigationStore.Config
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import dev.zacsweers.metro.createGraphFactory

internal class ExportChildBuilder(private val dependencies: ExportAppDependencies) :
    MainFlowChildBuilder {

    override fun build(
        config: Config,
        componentContext: ComponentContext,
        mainFlowGraphProviders: MainFlowGraphProviders,
    ): MainFlowComponent.Child {
        val graph = createGraphFactory<ExportGraph.Factory>()
            .create(
                dependencies = dependencies,
                flowDependencies = mainFlowGraphProviders,
            )
        val sessionStore = componentContext.instanceKeeper.getStore {
            graph.sessionStoreFactory.create()
        }
        return MainFlowComponent.Child.Export(
            component = graph.componentFactory.create(
                componentContext = componentContext,
                sessionStore = sessionStore,
            ),
        )
    }
}
