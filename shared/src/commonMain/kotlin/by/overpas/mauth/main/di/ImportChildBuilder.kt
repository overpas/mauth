package by.overpas.mauth.main.di

import by.overpas.mauth.feature.add.importing.di.ImportAppDependencies
import by.overpas.mauth.feature.add.importing.di.ImportGraph
import by.overpas.mauth.main.MainFlowComponent
import by.overpas.mauth.main.MainFlowNavigationStore.Config
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.childContext
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import dev.zacsweers.metro.createGraphFactory

internal class ImportChildBuilder(private val dependencies: ImportAppDependencies) :
    MainFlowChildBuilder {

    override fun build(
        config: Config,
        componentContext: ComponentContext,
        mainFlowGraphProviders: MainFlowGraphProviders,
    ): MainFlowComponent.Child {
        val graph = createGraphFactory<ImportGraph.Factory>()
            .create(
                dependencies = dependencies,
                flowDependencies = mainFlowGraphProviders,
            )
        val sessionStore = componentContext.instanceKeeper.getStore {
            graph.sessionStoreFactory.create()
        }
        val cameraAccessStore = componentContext.instanceKeeper.getStore {
            graph.cameraAccessStoreFactory.create(autoInit = true)
        }
        val cameraAccessRequests =
            graph.cameraAccessRequestsFactory.create(store = cameraAccessStore)
        return MainFlowComponent.Child.Import(
            component = graph.componentFactory.create(
                componentContext = componentContext,
                sessionStore = sessionStore,
                cameraAccessRequests = cameraAccessRequests,
            ),
            importScannerComponent = graph.scannerFactory.create(
                componentContext = componentContext.childContext(key = "scanner"),
                sessionStore = sessionStore,
            ),
            cameraAccessComponent = graph.cameraAccessFactory.create(
                componentContext = componentContext.childContext(key = "cameraAccess"),
                store = cameraAccessStore,
            ),
        )
    }
}
