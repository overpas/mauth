package by.overpas.mauth.di

import by.overpas.mauth.RootComponent
import by.overpas.mauth.feature.export.di.ExportAppDependencies
import by.overpas.mauth.feature.export.di.ExportGraph
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import dev.zacsweers.metro.createGraphFactory

internal class ExportChildBuilder(private val dependencies: ExportAppDependencies) :
    RootChildBuilder {

    override fun build(
        componentContext: ComponentContext,
        rootGraphProviders: RootGraphProviders,
    ): RootComponent.Child {
        val graph = createGraphFactory<ExportGraph.Factory>()
            .create(
                dependencies = dependencies,
                rootDependencies = rootGraphProviders,
            )
        val sessionStore = componentContext.instanceKeeper.getStore {
            graph.sessionStoreFactory.create()
        }
        return RootComponent.Child.Export(
            component = graph.componentFactory.create(
                componentContext = componentContext,
                sessionStore = sessionStore,
            ),
        )
    }
}
