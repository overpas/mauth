package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.feature.add.importing.di.ImportGraph
import by.overpas.mauth.feature.add.importing.ui.ImportScreen
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.childContext
import com.arkivanov.mvikotlin.core.instancekeeper.getStore

class ImportScreenFactory(private val graph: ImportGraph) {

    fun create(componentContext: ComponentContext): ImportScreen {
        val sessionStore = componentContext.instanceKeeper.getStore {
            graph.sessionStoreFactory.create()
        }
        val cameraAccessStore = componentContext.instanceKeeper.getStore {
            graph.cameraAccessStoreFactory.create(autoInit = true)
        }
        val cameraAccessRequests =
            graph.cameraAccessRequestsFactory.create(store = cameraAccessStore)
        return ImportScreen(
            component = graph.componentFactory.create(
                componentContext = componentContext,
                sessionStore = sessionStore,
                cameraAccessRequests = cameraAccessRequests,
            ),
            scanner = graph.scannerFactory.create(
                componentContext = componentContext.childContext(key = "scanner"),
                sessionStore = sessionStore,
            ),
            cameraAccess = graph.cameraAccessFactory.create(
                componentContext = componentContext.childContext(key = "cameraAccess"),
                store = cameraAccessStore,
            ),
        )
    }
}
