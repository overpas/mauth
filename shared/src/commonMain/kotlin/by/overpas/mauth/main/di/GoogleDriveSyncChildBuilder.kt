package by.overpas.mauth.main.di

import by.overpas.mauth.feature.sync.di.GoogleDriveSyncAppDependencies
import by.overpas.mauth.feature.sync.di.GoogleDriveSyncGraph
import by.overpas.mauth.main.MainFlowComponent
import by.overpas.mauth.main.MainFlowNavigationStore.Config
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.childContext
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import dev.zacsweers.metro.createGraphFactory

internal class GoogleDriveSyncChildBuilder(
    private val dependencies: GoogleDriveSyncAppDependencies,
) : MainFlowChildBuilder {

    override fun build(
        config: Config,
        componentContext: ComponentContext,
        mainFlowGraphProviders: MainFlowGraphProviders,
    ): MainFlowComponent.Child {
        val graph = createGraphFactory<GoogleDriveSyncGraph.Factory>()
            .create(
                dependencies = dependencies,
                flowDependencies = mainFlowGraphProviders,
            )
        val confirmationStore = componentContext.instanceKeeper.getStore {
            graph.confirmationStoreFactory.create(autoInit = true)
        }
        return MainFlowComponent.Child.GoogleDriveSync(
            component = graph.componentFactory.create(
                componentContext = componentContext,
                confirmationRequests =
                graph.confirmationRequestsFactory.create(store = confirmationStore),
            ),
            confirmationComponent = graph.confirmationFactory.create(
                componentContext = componentContext.childContext(key = "confirmation"),
                store = confirmationStore,
            ),
        )
    }
}
